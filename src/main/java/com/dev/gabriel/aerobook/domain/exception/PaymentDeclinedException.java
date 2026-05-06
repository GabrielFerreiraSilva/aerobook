package com.dev.gabriel.aerobook.domain.exception;

public class PaymentDeclinedException extends RuntimeException{
    public PaymentDeclinedException(String message){
        super(message);
    }
}
