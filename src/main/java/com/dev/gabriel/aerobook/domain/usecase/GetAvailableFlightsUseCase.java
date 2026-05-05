package com.dev.gabriel.aerobook.domain.usecase;

import java.time.LocalDate;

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

    @Cacheable(value = "flights", 
               key = "{#origin, #destination, #date, #pageable.pageNumber, #pageable.pageSize}",
               unless = "#result.isEmpty()")
    public Page<Flight> findAvailableFlights(String origin, String destination, LocalDate date, Pageable pageable) {
        return flightRepository.findAvailableFlights(origin, destination, date, pageable);
    }
}
