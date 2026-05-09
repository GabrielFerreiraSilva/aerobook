package com.dev.gabriel.aerobook.infrastructure.repository;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.dev.gabriel.aerobook.domain.entity.Flight;

public interface FlightRepository extends JpaRepository<Flight, UUID> {

    @Query("""
        SELECT f
        FROM Flight f
        WHERE f.origin = :origin
          AND f.destination = :destination
    """)
    Page<Flight> findAvailableFlightsWithoutDate(
        @Param("origin") String origin,
        @Param("destination") String destination,
        Pageable pageable
    );

    @Query("""
        SELECT f
        FROM Flight f
        WHERE f.origin = :origin
          AND f.destination = :destination
          AND f.departureDate BETWEEN :startOfDay AND :endOfDay
    """)
    Page<Flight> findAvailableFlightsWithDate(
        @Param("origin") String origin,
        @Param("destination") String destination,
        @Param("startOfDay") LocalDateTime startOfDay,
        @Param("endOfDay") LocalDateTime endOfDay,
        Pageable pageable
    );
}