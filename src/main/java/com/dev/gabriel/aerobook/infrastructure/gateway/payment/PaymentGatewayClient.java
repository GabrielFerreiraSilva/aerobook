package com.dev.gabriel.aerobook.infrastructure.gateway.payment;

import org.springframework.stereotype.Component;

import com.dev.gabriel.aerobook.domain.port.PaymentGatewayPort;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class PaymentGatewayClient implements PaymentGatewayPort {

    @Override
    public void processPayment(String paymentToken) {
        log.info("[SIMULAÇÃO] Enviando token {} para a API de Pagamentos...", paymentToken);
        
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info("[SIMULAÇÃO] Pagamento APROVADO com sucesso!");
    }
}