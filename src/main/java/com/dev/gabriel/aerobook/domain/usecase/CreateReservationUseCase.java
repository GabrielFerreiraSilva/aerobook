package com.dev.gabriel.aerobook.domain.usecase;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.dev.gabriel.aerobook.api.dto.request.ReservationRequest;
import com.dev.gabriel.aerobook.domain.entity.Reservation;
import com.dev.gabriel.aerobook.domain.exception.PaymentDeclinedException;
import com.dev.gabriel.aerobook.domain.port.PaymentGatewayPort;
import com.dev.gabriel.aerobook.infrastructure.config.RabbitConfig;
import com.dev.gabriel.aerobook.infrastructure.messaging.event.ReservationConfirmedEvent;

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
            log.error("Pagamento falhou definitivamente. Compensando reserva: {}", reservation.getId(), e);
            persistenceService.compensate(reservation.getId());
            throw new PaymentDeclinedException("Falha ao processar o pagamento.");
        }

        Reservation confirmed = persistenceService.confirm(reservation.getId());
        
        publishConfirmationEvent(confirmed);
        
        return confirmed;
    }

    private void publishConfirmationEvent(Reservation confirmed) {
        try {
            ReservationConfirmedEvent event = new ReservationConfirmedEvent(
                confirmed.getCode(), 
                confirmed.getPassengerName()
            );
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE_NAME, RabbitConfig.ROUTING_KEY, event);
        } catch (Exception e) {
            log.error("Reserva {} confirmada, mas falha ao publicar evento no RabbitMQ.", confirmed.getId(), e);
        }
    }
}