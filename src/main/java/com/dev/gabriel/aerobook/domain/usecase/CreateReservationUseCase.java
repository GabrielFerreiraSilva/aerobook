package com.dev.gabriel.aerobook.domain.usecase;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dev.gabriel.aerobook.api.dto.request.ReservationRequest;
import com.dev.gabriel.aerobook.domain.entity.Flight;
import com.dev.gabriel.aerobook.domain.entity.Reservation;
import com.dev.gabriel.aerobook.domain.enums.ReservationStatus;
import com.dev.gabriel.aerobook.domain.exception.FlightNotFoundException;
import com.dev.gabriel.aerobook.domain.exception.FlightSoldOutException;
import com.dev.gabriel.aerobook.infrastructure.gateway.payment.PaymentGatewayPort;
import com.dev.gabriel.aerobook.infrastructure.repository.FlightRepository;
import com.dev.gabriel.aerobook.infrastructure.repository.ReservationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CreateReservationUseCase {

    private final ReservationRepository reservationRepository;
    private final FlightRepository flightRepository;
    private final PaymentGatewayPort paymentGateway;

    @Transactional
    public Reservation createReservation(ReservationRequest request) {

        Flight flight = flightRepository.findById(request.flightId()).orElseThrow(
            () -> new FlightNotFoundException(
                "Não há voos disponíveis com o ID " + request.flightId())
        );
                
        if (!flight.hasAvailableSeats()) {
            throw new FlightSoldOutException(
                "Não há mais assentos disponíveis para o voo com o ID " + flight.getId()
            );
        }
        flight.decreaseSeats(1); 

        paymentGateway.processPayment(request.paymentToken());

        Reservation reservation = Reservation.builder()
                .flight(flight)
                .passengerName(request.passengerName())
                .passengerDocument(request.passengerDocument())
                .code(generateReservationCode())
                .status(ReservationStatus.CONFIRMED)
                .build();

        reservationRepository.save(reservation);

        return reservation;
    }

    private String generateReservationCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}