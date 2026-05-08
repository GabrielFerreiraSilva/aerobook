package com.dev.gabriel.aerobook.infrastructure.gateway.exception;

public class PaymentIntegrationException extends RuntimeException {
    public PaymentIntegrationException(String message) {
        super(message);
    }
}
