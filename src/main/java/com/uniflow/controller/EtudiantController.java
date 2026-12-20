package com.uniflow.controller;

import com.uniflow.exception.ConflictException;
import com.uniflow.exception.ResourceNotFoundException;
import com.uniflow.model.Etudiant;
import com.uniflow.repository.EtudiantRepository;
import com.uniflow.repository.InscriptionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/etudiants")
@Tag(name = "Étudiants", description = "Gestion des étudiants")
public class EtudiantController {

    private final EtudiantRepository etudiants;
    private final InscriptionRepository inscriptions;

    public EtudiantController(EtudiantRepository etudiants, InscriptionRepository inscriptions) {
        this.etudiants = etudiants;
        this.inscriptions = inscriptions;
    }

    @GetMapping
    @Operation(summary = "Lister les étudiants, avec recherche par nom ou par formation")
    public List<Etudiant> lister(@RequestParam(required = false) String nom,
                                 @RequestParam(required = false) Long formationId) {
        if (formationId != null) {
            return etudiants.findByFormationId(formationId);
        }
        if (nom != null && !nom.isBlank()) {
            return etudiants.findByNomContainingIgnoreCase(nom.trim());
        }
        return etudiants.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un étudiant")
    public Etudiant consulter(@PathVariable Long id) {
        return trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter un étudiant")
    public Etudiant ajouter(@Valid @RequestBody Etudiant etudiant) {
        if (etudiants.existsByEmail(etudiant.getEmail())) {
            throw new ConflictException("Cet email est déjà utilisé");
        }
        etudiant.setId(null);
        return etudiants.save(etudiant);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un étudiant")
    public Etudiant modifier(@PathVariable Long id, @Valid @RequestBody Etudiant donnees) {
        Etudiant etudiant = trouver(id);
        if (etudiants.existsByEmailAndIdNot(donnees.getEmail(), id)) {
            throw new ConflictException("Cet email est déjà utilisé");
        }
        etudiant.setNom(donnees.getNom());
        etudiant.setEmail(donnees.getEmail());
        return etudiants.save(etudiant);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    @Operation(summary = "Supprimer un étudiant (et ses inscriptions)")
    public void supprimer(@PathVariable Long id) {
        Etudiant etudiant = trouver(id);
        inscriptions.deleteAll(inscriptions.findByEtudiantId(id));
        etudiants.delete(etudiant);
    }

    private Etudiant trouver(Long id) {
        return etudiants.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable : " + id));
    }
}
