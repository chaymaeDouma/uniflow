package com.uniflow.controller;

import com.uniflow.exception.ConflictException;
import com.uniflow.exception.ResourceNotFoundException;
import com.uniflow.model.Formation;
import com.uniflow.repository.FormationRepository;
import com.uniflow.repository.InscriptionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formations")
@Tag(name = "Formations", description = "Gestion des formations")
public class FormationController {

    private final FormationRepository formations;
    private final InscriptionRepository inscriptions;

    public FormationController(FormationRepository formations, InscriptionRepository inscriptions) {
        this.formations = formations;
        this.inscriptions = inscriptions;
    }

    @GetMapping
    @Operation(summary = "Lister les formations, avec recherche par titre")
    public List<Formation> lister(@RequestParam(required = false) String titre) {
        if (titre != null && !titre.isBlank()) {
            return formations.findByTitreContainingIgnoreCase(titre.trim());
        }
        return formations.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une formation")
    public Formation consulter(@PathVariable Long id) {
        return trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter une formation")
    public Formation ajouter(@Valid @RequestBody Formation formation) {
        if (formations.existsByTitre(formation.getTitre())) {
            throw new ConflictException("Une formation porte déjà ce titre");
        }
        formation.setId(null);
        return formations.save(formation);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une formation")
    public Formation modifier(@PathVariable Long id, @Valid @RequestBody Formation donnees) {
        Formation formation = trouver(id);
        if (formations.existsByTitreAndIdNot(donnees.getTitre(), id)) {
            throw new ConflictException("Une formation porte déjà ce titre");
        }
        formation.setTitre(donnees.getTitre());
        formation.setDescription(donnees.getDescription());
        formation.setDureeHeures(donnees.getDureeHeures());
        return formations.save(formation);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    @Operation(summary = "Supprimer une formation (et ses inscriptions)")
    public void supprimer(@PathVariable Long id) {
        Formation formation = trouver(id);
        inscriptions.deleteAll(inscriptions.findByFormationId(id));
        formations.delete(formation);
    }

    private Formation trouver(Long id) {
        return formations.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Formation introuvable : " + id));
    }
}
