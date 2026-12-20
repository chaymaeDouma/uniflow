package com.uniflow.dto;

import jakarta.validation.constraints.NotNull;

/** Données envoyées pour inscrire un étudiant à une formation. */
public record InscriptionRequest(
        @NotNull(message = "L'étudiant est obligatoire") Long etudiantId,
        @NotNull(message = "La formation est obligatoire") Long formationId) {
}
