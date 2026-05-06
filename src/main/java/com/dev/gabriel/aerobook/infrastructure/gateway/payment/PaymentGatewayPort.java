package com.dev.gabriel.aerobook.infrastructure.gateway.payment;

public interface PaymentGatewayPort {
    void processPayment(String paymentToken);
}
