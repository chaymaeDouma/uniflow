package com.uniflow.exception;

/** Conflit avec une donnée existante (doublon...) : renvoie le code HTTP 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
