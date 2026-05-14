package com.dev.gabriel.aerobook.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.dev.gabriel.aerobook.domain.exception.FlightSoldOutException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "flights", indexes = @Index(name = "idx_flight_number", columnList = "number"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder(toBuilder = true)
public class Flight {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 10)
    private String number;

    @Column(nullable = false, length = 4)
    private String origin;

    @Column(nullable = false, length = 4)
    private String destination;

    @Column(nullable = false)
    private LocalDateTime departureDate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer availableSeats;
    
    @Version
    private Long version;

    public void increaseSeats(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                "A quantidade de assentos para acrescentar deve ser maior que zero.");
        }
        this.availableSeats += quantity;
    }

    public void decreaseSeats(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade de assentos para remover deve ser maior que zero.");
        }
        if (this.availableSeats < quantity) {
            throw new FlightSoldOutException("Assentos insuficientes.");
        }
        this.availableSeats -= quantity;
    }

    public boolean hasAvailableSeats(){
        return this.availableSeats > 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Flight that)) return false;
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
