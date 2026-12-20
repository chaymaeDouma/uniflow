package com.uniflow.controller;

import com.uniflow.model.Etudiant;
import com.uniflow.model.Formation;
import com.uniflow.repository.EtudiantRepository;
import com.uniflow.repository.FormationRepository;
import com.uniflow.repository.InscriptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Tests d'API des formations et des inscriptions. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InscriptionApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private EtudiantRepository etudiants;
    @Autowired
    private FormationRepository formations;
    @Autowired
    private InscriptionRepository inscriptions;

    private Etudiant sara;
    private Formation devops;

    @BeforeEach
    void preparer() {
        inscriptions.deleteAll();
        etudiants.deleteAll();
        formations.deleteAll();
        sara = etudiants.save(new Etudiant("Sara Alaoui", "sara@univ.ma"));
        devops = formations.save(new Formation("DevOps", "Chaîne CI/CD", 40));
    }

    private String inscription(Long etudiantId, Long formationId) {
        return "{\"etudiantId\":" + etudiantId + ",\"formationId\":" + formationId + "}";
    }

    @Test
    void ajouterUneFormationSansTitreRenvoie400() throws Exception {
        mvc.perform(post("/api/formations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"\",\"dureeHeures\":10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Le titre est obligatoire"));
    }

    @Test
    void inscrireUnEtudiantRenvoie201() throws Exception {
        mvc.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON)
                        .content(inscription(sara.getId(), devops.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.etudiant.email").value("sara@univ.ma"))
                .andExpect(jsonPath("$.formation.titre").value("DevOps"));
    }

    @Test
    void inscrireDeuxFoisRenvoie409() throws Exception {
        mvc.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON)
                .content(inscription(sara.getId(), devops.getId())));

        mvc.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON)
                        .content(inscription(sara.getId(), devops.getId())))
                .andExpect(status().isConflict());
    }

    @Test
    void inscrireAUneFormationInexistanteRenvoie404() throws Exception {
        mvc.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON)
                        .content(inscription(sara.getId(), 9999L)))
                .andExpect(status().isNotFound());
    }

    @Test
    void rechercherLesEtudiantsParFormation() throws Exception {
        etudiants.save(new Etudiant("Karim Bennani", "karim@univ.ma"));
        mvc.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON)
                .content(inscription(sara.getId(), devops.getId())));

        mvc.perform(get("/api/etudiants").param("formationId", devops.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("Sara Alaoui"));
    }
}
