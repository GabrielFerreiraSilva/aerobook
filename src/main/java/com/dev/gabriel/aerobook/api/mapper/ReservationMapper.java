package com.dev.gabriel.aerobook.api.mapper;

import com.dev.gabriel.aerobook.api.dto.response.ReservationResponse;
import com.dev.gabriel.aerobook.domain.entity.Reservation;

public class ReservationMapper {
    private ReservationMapper(){}

    public static ReservationResponse toResponse(Reservation reservation){
        return new ReservationResponse(
            reservation.getCode(),
            reservation.getPassengerName(),
            reservation.getPassengerDocument(),
            reservation.getFlight().getId(),
            reservation.getStatus()
        );
    }
}
