CREATE TABLE reservations (
    id UUID PRIMARY KEY,
    code VARCHAR(255) NOT NULL UNIQUE,
    flight_id UUID NOT NULL,
    passenger_name VARCHAR(255) NOT NULL,
    passenger_document VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    
    CONSTRAINT fk_reservation_flight 
        FOREIGN KEY (flight_id) 
        REFERENCES flights(id)
);

CREATE INDEX idx_reservation_code ON reservations(code);