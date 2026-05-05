package com.dev.gabriel.aerobook.infrastructure.seeder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.random.RandomGenerator;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.dev.gabriel.aerobook.domain.entity.Flight;
import com.dev.gabriel.aerobook.infrastructure.repository.FlightRepository;

import lombok.RequiredArgsConstructor;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class FlightDataSeeder implements CommandLineRunner {

    private final FlightRepository flightRepository;

    private static final List<String> ORIGINS = List.of(
        "GRU", "GIG", "BSB", "CNF", "VCP", "REC", "SSA", "POA", "FOR", "CWB"
    );
    private static final List<String> DESTINATIONS = List.of(
        "JFK", "LHR", "CDG", "MAD", "EZE", "MCO", "LIS", "FRA", "SCL", "MEX"
    );

    @Override
    public void run(String... args) {
        if (flightRepository.count() == 0) {
            seedFlights();
        }
    }

    private void seedFlights() {
        LocalDate startDate = LocalDate.now().plusDays(1);
        RandomGenerator g = RandomGenerator.getDefault(); 

        for (int day = 0; day < 5; day++) {
            LocalDate flightDate = startDate.plusDays(day);
            
            for (int flightOfDay = 0; flightOfDay < 5; flightOfDay++) {
                String origin = ORIGINS.get(g.nextInt(ORIGINS.size()));
                String destination = DESTINATIONS.get(g.nextInt(DESTINATIONS.size()));
                
                LocalTime randomTime = LocalTime.of(g.nextInt(24), g.nextInt(60));
                LocalDateTime departureDateTime = LocalDateTime.of(flightDate, randomTime);

                Flight flight = Flight.builder()
                    .number("FL" + String.format("%04d", g.nextInt(10000)))
                    .origin(origin)
                    .destination(destination)
                    .departureDate(departureDateTime)
                    .price(generateRandomPrice(g)) 
                    .availableSeats(g.nextInt(50, 201))
                    .build();

                flightRepository.save(flight);
            }
        }
    }

    private BigDecimal generateRandomPrice(RandomGenerator g) {
        double price = g.nextDouble(800.0, 5000.0);
        return BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP);
    }
}