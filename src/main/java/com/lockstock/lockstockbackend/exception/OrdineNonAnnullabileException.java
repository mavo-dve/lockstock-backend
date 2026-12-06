package com.lockstock.lockstockbackend.exception;

public class OrdineNonAnnullabileException extends RuntimeException {
    public OrdineNonAnnullabileException(String message) {
        super(message);
    }
}
