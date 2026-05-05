package com.dev.gabriel.aerobook.api.mapper;

import com.dev.gabriel.aerobook.api.dto.response.FlightResponse;
import com.dev.gabriel.aerobook.domain.entity.Flight;

public class FlightMapper {
    private FlightMapper(){}

    public static FlightResponse toResponse(Flight flight){
        return new FlightResponse(
            flight.getId(),
            flight.getNumber(),
            flight.getOrigin(),
            flight.getDestination(),
            flight.getDepartureDate(),
            flight.getPrice(),
            flight.getAvailableSeats()
        );
    }
}
