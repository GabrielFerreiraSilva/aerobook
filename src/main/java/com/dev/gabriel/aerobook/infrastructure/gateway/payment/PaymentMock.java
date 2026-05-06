package com.dev.gabriel.aerobook.infrastructure.gateway.payment;

import org.springframework.stereotype.Component;

@Component
public class PaymentMock implements PaymentGatewayPort{

    @Override
    public void processPayment(String paymentToken) {
        System.out.println("Payment processed");
    } 
}
