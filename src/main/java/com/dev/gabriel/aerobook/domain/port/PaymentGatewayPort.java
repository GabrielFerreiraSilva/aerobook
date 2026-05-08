package com.dev.gabriel.aerobook.domain.port;

public interface PaymentGatewayPort {
    void processPayment(String paymentToken);
}
