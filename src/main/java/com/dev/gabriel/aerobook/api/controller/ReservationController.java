package com.dev.gabriel.aerobook.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dev.gabriel.aerobook.api.dto.request.ReservationRequest;
import com.dev.gabriel.aerobook.api.dto.response.ReservationResponse;
import com.dev.gabriel.aerobook.api.mapper.ReservationMapper;
import com.dev.gabriel.aerobook.domain.entity.Reservation;
import com.dev.gabriel.aerobook.domain.usecase.CreateReservationUseCase;
import com.dev.gabriel.aerobook.domain.usecase.FindReservationUseCase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final CreateReservationUseCase createReservationUseCase;
    private final FindReservationUseCase findReservationUseCase;
    
    @GetMapping("/{code}")
    public ResponseEntity<ReservationResponse> findReservation(
        @PathVariable(value = "code") String code){

        Reservation reservation = this.findReservationUseCase.findReservation(code);
        ReservationResponse response = ReservationMapper.toResponse(reservation);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
        @Valid @RequestBody ReservationRequest request){

        Reservation reservation = this.createReservationUseCase.createReservation(request);
        ReservationResponse response = ReservationMapper.toResponse(reservation);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
