package com.dev.gabriel.aerobook.infrastructure;

import com.dev.gabriel.aerobook.api.dto.request.ReservationRequest;
import com.dev.gabriel.aerobook.config.BaseIntegrationTest;
import com.dev.gabriel.aerobook.domain.entity.Flight;
import com.dev.gabriel.aerobook.domain.exception.PaymentDeclinedException;
import com.dev.gabriel.aerobook.domain.usecase.CreateReservationUseCase;
import com.dev.gabriel.aerobook.infrastructure.repository.FlightRepository;
import com.dev.gabriel.aerobook.infrastructure.repository.ReservationRepository;
import com.github.tomakehurst.wiremock.stubbing.Scenario;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

@TestPropertySource(properties = {
    "resilience4j.retry.instances.paymentAPI.wait-duration=100ms"
})
class ResilienceAndConcurrencyTest extends BaseIntegrationTest {

    @Autowired
    private CreateReservationUseCase createReservationUseCase;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @BeforeEach
    void resetWireMock() {
        wireMockServer.resetRequests(); 
    }

    @Test
    @DisplayName("Teste de Overbooking (Optimistic Lock) com 5 Threads simultâneas")
    void testOverbookingOptimisticLock() throws InterruptedException {
        Flight flight = flightRepository.save(Flight.builder()
            .origin("JFK")
            .destination("LHR")
            .availableSeats(1)
            .number("AA1225")
            .departureDate(LocalDateTime.of(2026, 7, 1, 22, 30))
            .price(BigDecimal.valueOf(3556.65))
            .build());
        
        int numberOfThreads = 5;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch startGun = new CountDownLatch(1);
        CountDownLatch finishLine = new CountDownLatch(numberOfThreads);
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger exceptionCount = new AtomicInteger(0);

        wireMockServer.stubFor(post(urlEqualTo("/api/payments")).willReturn(aResponse().withStatus(200)));

        for (int i = 0; i < numberOfThreads; i++) {
            executor.submit(() -> {
                try {
                    ReservationRequest request = new ReservationRequest(flight.getId(), "Passageiro", "123", "tok");
                    startGun.await(); 
                    createReservationUseCase.createReservation(request);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    exceptionCount.incrementAndGet();
                } finally {
                    finishLine.countDown();
                }
            });
        }

        startGun.countDown();
        finishLine.await();

        assertThat(successCount.get()).isEqualTo(1); 
        assertThat(exceptionCount.get()).isEqualTo(4);
        
        Flight updatedFlight = flightRepository.findById(flight.getId()).orElseThrow();
        assertThat(updatedFlight.getAvailableSeats()).isZero(); 
    }

    @Test
    @DisplayName("Deve tentar pagamento 3 vezes (Retry) antes de concluir com sucesso")
    void testPaymentRetryMechanism() {
        wireMockServer.resetAll();

        Flight flight = flightRepository.save(Flight.builder()
            .origin("MAD")
            .destination("CDG")
            .availableSeats(5)
            .number("AA1225")
            .departureDate(LocalDateTime.of(2026, 7, 1, 22, 30))
            .price(BigDecimal.valueOf(3556.65))
            .build());
        ReservationRequest request = new ReservationRequest(flight.getId(), "Passageiro", "123", "tok_retry");

        wireMockServer.stubFor(post(urlEqualTo("/api/payments"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(500))
                .willSetStateTo("Segunda Tentativa"));

        wireMockServer.stubFor(post(urlEqualTo("/api/payments"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs("Segunda Tentativa")
                .willReturn(aResponse().withStatus(500))
                .willSetStateTo("Terceira Tentativa"));

        wireMockServer.stubFor(post(urlEqualTo("/api/payments"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs("Terceira Tentativa")
                .willReturn(aResponse().withStatus(200)));

        var reservation = createReservationUseCase.createReservation(request);

        assertThat(reservation).isNotNull();
        wireMockServer.verify(3, postRequestedFor(urlEqualTo("/api/payments")));
    }

    @Test
    @DisplayName("Deve fazer Compensação (Rollback) se o gateway de pagamento estiver offline de vez")
    void testCompensationWhenPaymentFails() {
        Flight flight = flightRepository.save(Flight.builder().origin("LIS")
            .destination("YYZ")
            .availableSeats(10)
            .number("AA1225")
            .departureDate(LocalDateTime.of(2026, 7, 1, 22, 30))
            .price(BigDecimal.valueOf(3556.65))
            .build());
        ReservationRequest request = new ReservationRequest(flight.getId(), "José", "123", "tok_fail");

        wireMockServer.stubFor(post(urlEqualTo("/api/payments")).willReturn(aResponse().withStatus(500)));

        org.junit.jupiter.api.Assertions.assertThrows(PaymentDeclinedException.class, () -> {
            createReservationUseCase.createReservation(request);
        });

        Flight updatedFlight = flightRepository.findById(flight.getId()).orElseThrow();
        assertThat(updatedFlight.getAvailableSeats()).isEqualTo(10);

        var reservations = reservationRepository.findAll();
        assertThat(reservations).hasSize(1);
        assertThat(reservations.get(0).getStatus().name()).isEqualTo("PAYMENT_FAILED");
    }
}
