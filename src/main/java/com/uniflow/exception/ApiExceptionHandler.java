package com.uniflow.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gestion centralisée des erreurs : chaque erreur renvoie un code HTTP adapté
 * et un JSON {"status", "erreur", "message", "date"}.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /** 400 : données invalides (validation @NotBlank, @Email...). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(erreur -> erreur.getDefaultMessage())
                .orElse("Données invalides");
        return reponse(HttpStatus.BAD_REQUEST, message);
    }

    /** 400 : JSON mal formé. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonInvalide(HttpMessageNotReadableException ex) {
        return reponse(HttpStatus.BAD_REQUEST, "Le corps de la requête est invalide");
    }

    /** 404 : ressource introuvable. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> introuvable(ResourceNotFoundException ex) {
        return reponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /** 409 : conflit (doublon détecté par l'application). */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, Object>> conflit(ConflictException ex) {
        return reponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    /** 409 : conflit détecté par la base (contrainte d'unicité). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> integrite(DataIntegrityViolationException ex) {
        return reponse(HttpStatus.CONFLICT, "Cette donnée existe déjà ou est encore utilisée");
    }

    private ResponseEntity<Map<String, Object>> reponse(HttpStatus status, String message) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("status", status.value());
        corps.put("erreur", status.getReasonPhrase());
        corps.put("message", message);
        corps.put("date", LocalDateTime.now().toString());
        return ResponseEntity.status(status).body(corps);
    }
}
