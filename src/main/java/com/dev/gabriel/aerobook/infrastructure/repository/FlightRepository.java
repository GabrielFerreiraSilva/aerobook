package com.dev.gabriel.aerobook.infrastructure.repository;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.dev.gabriel.aerobook.domain.entity.Flight;

public interface FlightRepository extends JpaRepository<Flight, UUID>{

    @Query("SELECT f FROM Flight f WHERE f.origin = :origin " +
       "AND f.destination = :destination " +
       "AND (cast(:date as localdate) IS NULL OR f.departureDate = :date)")
    Page<Flight> findAvailableFlights(
        @Param("origin") String origin, 
        @Param("destination") String destination, 
        @Param("date") LocalDate date, 
        Pageable pageable
    );
}
