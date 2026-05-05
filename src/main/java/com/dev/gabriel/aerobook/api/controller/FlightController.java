package com.dev.gabriel.aerobook.api.controller;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dev.gabriel.aerobook.api.dto.response.FlightResponse;
import com.dev.gabriel.aerobook.api.mapper.FlightMapper;
import com.dev.gabriel.aerobook.domain.entity.Flight;
import com.dev.gabriel.aerobook.domain.usecase.GetAvailableFlightsUseCase;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/flights")
@RequiredArgsConstructor
public class FlightController {
    private final GetAvailableFlightsUseCase getAvailableFlightsUseCase;
    
    @GetMapping
    public ResponseEntity<Page<FlightResponse>> getAvailableFlights(
        @RequestParam @NotBlank(message = "O código do aeroporto de origem é obrigatório") String origin,
        @RequestParam @NotBlank(message = "O código do aeroporto de destino é obrigatório") String destination,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        Pageable pageable 
    ){
        Page<Flight> flights = this.getAvailableFlightsUseCase.findAvailableFlights(origin, destination, date, pageable);
        Page<FlightResponse> responses = flights.map(FlightMapper::toResponse);

        return ResponseEntity.ok(responses);
    }
}
