package com.dev.gabriel.aerobook.domain.usecase;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.dev.gabriel.aerobook.api.dto.request.ReservationRequest;
import com.dev.gabriel.aerobook.domain.entity.Reservation;
import com.dev.gabriel.aerobook.domain.exception.PaymentDeclinedException;
import com.dev.gabriel.aerobook.infrastructure.config.RabbitConfig;
import com.dev.gabriel.aerobook.infrastructure.gateway.event.ReservationConfirmedEvent;
import com.dev.gabriel.aerobook.infrastructure.gateway.payment.PaymentGatewayPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreateReservationUseCase {
    private final ReservationPersistenceService persistenceService;
    private final PaymentGatewayPort paymentGateway;
    private final RabbitTemplate rabbitTemplate;

    public Reservation createReservation(ReservationRequest request) {
        Reservation reservation = persistenceService.createPending(request);

        try {
            paymentGateway.processPayment(request.paymentToken());
        } catch (Exception e) {
            log.error("Pagamento falhou definitivamente após retries. Compensando reserva: {}", reservation.getId());
            persistenceService.compensate(reservation.getId());
            throw new PaymentDeclinedException("Falha ao processar o pagamento.");
        }

        Reservation confirmed = persistenceService.confirm(reservation.getId());
        
        ReservationConfirmedEvent event = new ReservationConfirmedEvent(confirmed.getCode(), confirmed.getPassengerName());
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE_NAME, RabbitConfig.ROUTING_KEY, event);
        return confirmed;
    }
}