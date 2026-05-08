package com.dev.gabriel.aerobook.domain.usecase;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.dev.gabriel.aerobook.api.dto.request.ReservationRequest;
import com.dev.gabriel.aerobook.domain.entity.Flight;
import com.dev.gabriel.aerobook.domain.entity.Reservation;
import com.dev.gabriel.aerobook.domain.enums.ReservationStatus;
import com.dev.gabriel.aerobook.domain.exception.FlightNotFoundException;
import com.dev.gabriel.aerobook.domain.exception.FlightSoldOutException;
import com.dev.gabriel.aerobook.infrastructure.repository.FlightRepository;
import com.dev.gabriel.aerobook.infrastructure.repository.ReservationRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReservationPersistenceService {
    private final ReservationRepository reservationRepository;
    private final FlightRepository flightRepository;

    @Transactional
    public Reservation createPending(ReservationRequest request) {
        Flight flight = flightRepository.findById(request.flightId())
            .orElseThrow(() -> new FlightNotFoundException("Voo inexistente"));

        if (!flight.hasAvailableSeats()) {
            throw new FlightSoldOutException("Voo esgotado");
        }

        flight.decreaseSeats(1); 
        
        Reservation reservation = Reservation.builder()
            .flight(flight)
            .passengerName(request.passengerName())
            .passengerDocument(request.passengerDocument())
            .code(UUID.randomUUID().toString().substring(0, 8).toUpperCase())
            .status(ReservationStatus.PENDING)
            .build();
            
        return reservationRepository.save(reservation);
    }

    @Transactional
    public void compensate(UUID reservationId) {
        Reservation managedRes = reservationRepository.findById(reservationId).orElseThrow();
        
        managedRes.getFlight().increaseSeats(1);
        managedRes.fail();;
    }

    @Transactional
    public Reservation confirm(UUID reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId).orElseThrow();
        reservation.confirm();
        return reservation;
    }
}