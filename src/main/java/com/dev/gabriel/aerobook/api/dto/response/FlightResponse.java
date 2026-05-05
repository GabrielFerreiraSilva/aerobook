package com.dev.gabriel.aerobook.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record FlightResponse(
    UUID id,
    String number,
    String origin,
    String destination,
    LocalDateTime departureDate,
    BigDecimal price,
    Integer availableSeats
) {
}
