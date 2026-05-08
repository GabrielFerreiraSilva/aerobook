package com.dev.gabriel.aerobook.infrastructure.messaging.event;

public record ReservationConfirmedEvent(String reservationCode, String passengerName) {}
