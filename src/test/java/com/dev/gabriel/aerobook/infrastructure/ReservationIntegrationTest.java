package com.dev.gabriel.aerobook.infrastructure;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueInformation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import com.dev.gabriel.aerobook.config.BaseIntegrationTest;
import com.dev.gabriel.aerobook.domain.entity.Flight;
import com.dev.gabriel.aerobook.domain.entity.Reservation;
import com.dev.gabriel.aerobook.domain.enums.ReservationStatus;
import com.dev.gabriel.aerobook.domain.usecase.GetAvailableFlightsUseCase;
import com.dev.gabriel.aerobook.infrastructure.repository.FlightRepository;
import com.dev.gabriel.aerobook.infrastructure.repository.ReservationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import org.springframework.data.domain.Pageable;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReservationIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FlightRepository flightRepository;

    @MockitoSpyBean
    private GetAvailableFlightsUseCase getAvailableFlightsUseCase;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean
    private RestTemplate restTemplate;

    @Autowired
    private AmqpAdmin amqpAdmin;

    private static final WireMockServer wireMockServer =
        new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());

    @BeforeAll
    static void startWireMock() {
        wireMockServer.start();
    }

    @AfterAll
    static void stopWireMock() {
        wireMockServer.stop();
    }

    @BeforeEach
    void clearCache() {

        Cache cache = cacheManager.getCache("flights");

        if (cache != null) {
            cache.clear();
        }

        Mockito.clearInvocations(getAvailableFlightsUseCase);
    }

    @TestConfiguration
    static class TestConfig {

        @Bean
        public Queue reservationConfirmedQueue() {
            return new Queue("reservation.confirmed.queue", true);
        }
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("payment.gateway.url", wireMockServer::baseUrl);
    }

    @Test
    @DisplayName("Deve criar reserva com sucesso, confirmar no banco e enviar para o RabbitMQ")
    void testCompleteReservationFlow() throws Exception {

        Flight flight = flightRepository.save(
            Flight.builder()
                .origin("GRU")
                .destination("JFK")
                .availableSeats(10)
                .number("AA1225")
                .departureDate(LocalDateTime.of(2026, 7, 1, 22, 30))
                .price(BigDecimal.valueOf(3556.65))
                .build()
        );

        Queue queue = new Queue("reservation.confirmed.queue", true);
        amqpAdmin.declareQueue(queue);

        Binding binding = new Binding(
            "reservation.confirmed.queue",
            Binding.DestinationType.QUEUE,
            "reservation.exchange",
            "reservation.routing.key",
            null
        );

        amqpAdmin.declareBinding(binding);

        String requestJson = """
            {
                "flightId": "%s",
                "passengerName": "Gabriel",
                "passengerDocument": "12345678900",
                "paymentToken": "tok_123"
            }
            """.formatted(flight.getId());

        wireMockServer.stubFor(
            WireMock.post(WireMock.urlEqualTo("/api/payments"))
                .willReturn(
                    WireMock.aResponse()
                        .withStatus(200)
                )
        );

        mockMvc.perform(
                post("/v1/reservations")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestJson)
            )
            .andExpect(status().isCreated());

        List<Reservation> reservations = reservationRepository.findAll();

        assertThat(reservations).hasSize(1);

        assertThat(reservations.get(0).getStatus())
            .isEqualTo(ReservationStatus.CONFIRMED);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {

                QueueInformation queueInfo =
                    amqpAdmin.getQueueInfo("reservation.confirmed.queue");

                assertThat(queueInfo).isNotNull();

                assertThat(queueInfo.getMessageCount())
                    .isGreaterThan(0);
            });
    }

    @Test
    @DisplayName("Deve armazenar resultado no cache ao buscar voos")
    void testFlightCache() throws Exception {

        flightRepository.save(
            Flight.builder()
                .origin("GRU")
                .destination("MIA")
                .availableSeats(10)
                .number("AA100")
                .departureDate(LocalDate.now().atTime(10, 30))
                .price(BigDecimal.valueOf(1500))
                .build()
        );

        String origin = "GRU";
        String destination = "MIA";
        String date = LocalDate.now().toString();

        mockMvc.perform(
                get("/v1/flights")
                    .param("origin", origin)
                    .param("destination", destination)
                    .param("date", date)
            )
            .andExpect(status().isOk());

        mockMvc.perform(
                get("/v1/flights")
                    .param("origin", origin)
                    .param("destination", destination)
                    .param("date", date)
            )
            .andExpect(status().isOk());

        verify(getAvailableFlightsUseCase, times(1))
            .findAvailableFlights(
                eq(origin),
                eq(destination),
                eq(LocalDate.parse(date)),
                any(Pageable.class)
            );
    }

    @Test
    @DisplayName("Deve retornar Problem Details ao omitir campos obrigatórios")
    void testProblemDetailsValidation() throws Exception {

        String invalidPayload = """
            {
                "flightId": null,
                "passengerName": "",
                "passengerDocument": "",
                "paymentToken": null
            }
            """;

        mockMvc.perform(
                post("/v1/reservations")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(invalidPayload)
            )
            .andDo(print())
            .andExpect(status().isBadRequest());
    }
}