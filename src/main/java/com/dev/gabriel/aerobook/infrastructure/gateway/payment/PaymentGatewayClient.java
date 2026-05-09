package com.dev.gabriel.aerobook.infrastructure.gateway.payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import com.dev.gabriel.aerobook.domain.port.PaymentGatewayPort;
import com.dev.gabriel.aerobook.infrastructure.gateway.exception.PaymentIntegrationException;

import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PaymentGatewayClient implements PaymentGatewayPort {

    private final RestTemplate restTemplate;
    
    @Value("${payment.gateway.url}")
    private String paymentUrl;

    @Override
    @Retry(name = "paymentAPI") // Ativa o Retry configurado no YAML
    public void processPayment(String paymentToken) {
        try {
            restTemplate.postForEntity(paymentUrl + "/api/payments", paymentToken, String.class);
        } catch (RestClientResponseException e) {
            throw new PaymentIntegrationException("Erro ao comunicar com o Gateway de Pagamentos");
        }
    }
}