package com.uniflow.controller;

import com.uniflow.dto.InscriptionRequest;
import com.uniflow.exception.ConflictException;
import com.uniflow.exception.ResourceNotFoundException;
import com.uniflow.model.Etudiant;
import com.uniflow.model.Formation;
import com.uniflow.model.Inscription;
import com.uniflow.repository.EtudiantRepository;
import com.uniflow.repository.FormationRepository;
import com.uniflow.repository.InscriptionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inscriptions")
@Tag(name = "Inscriptions", description = "Inscription des étudiants aux formations")
public class InscriptionController {

    private final InscriptionRepository inscriptions;
    private final EtudiantRepository etudiants;
    private final FormationRepository formations;

    public InscriptionController(InscriptionRepository inscriptions,
                                 EtudiantRepository etudiants,
                                 FormationRepository formations) {
        this.inscriptions = inscriptions;
        this.etudiants = etudiants;
        this.formations = formations;
    }

    @GetMapping
    @Operation(summary = "Lister les inscriptions, filtrées par étudiant ou par formation")
    public List<Inscription> lister(@RequestParam(required = false) Long etudiantId,
                                    @RequestParam(required = false) Long formationId) {
        if (etudiantId != null) {
            return inscriptions.findByEtudiantId(etudiantId);
        }
        if (formationId != null) {
            return inscriptions.findByFormationId(formationId);
        }
        return inscriptions.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une inscription")
    public Inscription consulter(@PathVariable Long id) {
        return trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Inscrire un étudiant à une formation")
    public Inscription inscrire(@Valid @RequestBody InscriptionRequest demande) {
        Etudiant etudiant = etudiants.findById(demande.etudiantId())
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable : " + demande.etudiantId()));
        Formation formation = formations.findById(demande.formationId())
                .orElseThrow(() -> new ResourceNotFoundException("Formation introuvable : " + demande.formationId()));
        if (inscriptions.existsByEtudiantIdAndFormationId(etudiant.getId(), formation.getId())) {
            throw new ConflictException("L'étudiant est déjà inscrit à cette formation");
        }
        return inscriptions.save(new Inscription(etudiant, formation));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Annuler une inscription")
    public void annuler(@PathVariable Long id) {
        inscriptions.delete(trouver(id));
    }

    private Inscription trouver(Long id) {
        return inscriptions.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inscription introuvable : " + id));
    }
}
