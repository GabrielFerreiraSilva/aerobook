package com.dev.gabriel.aerobook.domain.exception;

public class FlightSoldOutException extends RuntimeException{
    public FlightSoldOutException(String message){
        super(message);
    }
}
