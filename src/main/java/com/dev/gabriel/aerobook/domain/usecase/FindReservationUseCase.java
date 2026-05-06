package com.dev.gabriel.aerobook.domain.usecase;

import org.springframework.stereotype.Service;

import com.dev.gabriel.aerobook.domain.entity.Reservation;
import com.dev.gabriel.aerobook.domain.exception.ReservationNotFoundException;
import com.dev.gabriel.aerobook.infrastructure.repository.ReservationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FindReservationUseCase {
    private final ReservationRepository reservationRepository;

    public Reservation findReservation(String code){
        return this.reservationRepository.findByCode(code).orElseThrow(
            () -> new ReservationNotFoundException(
                "Nenhuma reserva foi encontrada com código " + code
            )
        );
    }
}
