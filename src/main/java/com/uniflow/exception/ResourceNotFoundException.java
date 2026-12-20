package com.uniflow.exception;

/** Ressource introuvable : renvoie le code HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
