CREATE TABLE flights (
    id UUID PRIMARY KEY,
    number VARCHAR(10) NOT NULL,
    origin VARCHAR(4) NOT NULL,
    destination VARCHAR(4) NOT NULL,
    departure_date TIMESTAMP NOT NULL,
    price NUMERIC(12, 2) NOT NULL,
    available_seats INTEGER NOT NULL,
    version BIGINT NOT NULL
);

CREATE INDEX idx_flight_number ON flights (number);