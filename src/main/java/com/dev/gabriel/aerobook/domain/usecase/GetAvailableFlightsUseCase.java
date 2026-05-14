package com.dev.gabriel.aerobook.domain.usecase;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.dev.gabriel.aerobook.domain.entity.Flight;
import com.dev.gabriel.aerobook.infrastructure.repository.FlightRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GetAvailableFlightsUseCase {

    private final FlightRepository flightRepository;

    @Cacheable(
        value = "flights",
        key = "{#origin, #destination, #date, #pageable.pageNumber, #pageable.pageSize, #pageable.sort.toString()}",
        unless = "#result.isEmpty()"
    )
    public Page<Flight> findAvailableFlights(
        String origin,
        String destination,
        LocalDate date,
        Pageable pageable
    ) {

        if (date == null) {
            return flightRepository.findAvailableFlightsWithoutDate(
                origin,
                destination,
                pageable
            );
        }

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        return flightRepository.findAvailableFlightsWithDate(
            origin,
            destination,
            startOfDay,
            endOfDay,
            pageable
        );
    }
}
