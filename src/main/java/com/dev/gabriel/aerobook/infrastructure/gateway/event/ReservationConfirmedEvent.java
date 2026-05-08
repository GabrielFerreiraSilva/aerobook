package com.dev.gabriel.aerobook.infrastructure.gateway.event;

public record ReservationConfirmedEvent(String reservationCode, String passengerName) {}
