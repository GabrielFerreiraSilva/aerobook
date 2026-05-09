package com.dev.gabriel.aerobook;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.dev.gabriel.aerobook.domain.entity.Flight;
import com.dev.gabriel.aerobook.domain.exception.FlightSoldOutException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

class FlightDomainTest {

    @Test
    @DisplayName("Deve decrementar assento quando houver disponibilidade")
    void decreaseSeatsSuccessfully() {
        Flight flight = Flight.builder()
        .origin("GRU")
            .destination("JFK")
            .availableSeats(5)
            .number("AA1225")
            .departureDate(LocalDateTime.of(2026, 7, 1, 22, 30))
            .price(BigDecimal.valueOf(3556.65))
            .build();

        flight.decreaseSeats(1);

        assertThat(flight.getAvailableSeats()).isEqualTo(4);
        assertThat(flight.hasAvailableSeats()).isTrue();
    }

    @Test
    @DisplayName("Deve lançar FlightSoldOutException ao tentar decrementar voo esgotado")
    void decreaseSeatsThrowsExceptionWhenEmpty() {
        Flight flight = Flight.builder()
            .availableSeats(0)
            .build();

        assertThatThrownBy(() -> flight.decreaseSeats(1))
            .isInstanceOf(FlightSoldOutException.class)
            .hasMessageContaining("Assentos insuficientes.");
    }
}
