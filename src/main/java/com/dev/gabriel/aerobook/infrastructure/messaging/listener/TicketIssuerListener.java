package com.dev.gabriel.aerobook.infrastructure.messaging.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.dev.gabriel.aerobook.infrastructure.config.RabbitConfig;
import com.dev.gabriel.aerobook.infrastructure.messaging.event.ReservationConfirmedEvent;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class TicketIssuerListener {

    @RabbitListener(queues = RabbitConfig.QUEUE_TICKET_ISSUER)
    public void processTicket(ReservationConfirmedEvent event) {
        try {
            log.info("Recebido evento. Gerando PDF do bilhete para a reserva {}...", event.reservationCode());
            Thread.sleep(2000);
            
            log.info("Bilhete gerado e enviado por email para: {}", event.passengerName());
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Erro ao gerar bilhete para {}", event.passengerName(), e);
        }
    }
}