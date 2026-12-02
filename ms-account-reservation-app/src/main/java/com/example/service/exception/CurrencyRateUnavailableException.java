package com.example.service.exception;

public class CurrencyRateUnavailableException extends RuntimeException {
    public CurrencyRateUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
