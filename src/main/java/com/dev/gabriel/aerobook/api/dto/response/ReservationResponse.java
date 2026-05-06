package com.dev.gabriel.aerobook.api.dto.response;

import java.util.UUID;

import com.dev.gabriel.aerobook.domain.enums.ReservationStatus;

public record ReservationResponse(
    String code,
    String passengerName,
    String passengerDocument,
    UUID flightId,
    ReservationStatus status
) {
}
