package com.dev.gabriel.aerobook.infrastructure.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dev.gabriel.aerobook.domain.entity.Reservation;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> {
    Optional<Reservation> findByCode(String code);
}
