package com.uniflow.controller;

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

/** Tests d'API : on envoie des requêtes HTTP à l'application et on vérifie les réponses. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EtudiantApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private EtudiantRepository etudiants;
    @Autowired
    private FormationRepository formations;
    @Autowired
    private InscriptionRepository inscriptions;

    @BeforeEach
    void viderLaBase() {
        inscriptions.deleteAll();
        etudiants.deleteAll();
        formations.deleteAll();
    }

    private String json(String nom, String email) {
        return "{\"nom\":\"" + nom + "\",\"email\":\"" + email + "\"}";
    }

    @Test
    void ajouterUnEtudiantRenvoie201() throws Exception {
        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Sara Alaoui", "sara@univ.ma")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nom").value("Sara Alaoui"));
    }

    @Test
    void refuserUnEmailDejaUtiliseRenvoie409() throws Exception {
        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
                .content(json("Sara Alaoui", "sara@univ.ma")));

        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Autre Nom", "sara@univ.ma")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Cet email est déjà utilisé"));
    }

    @Test
    void refuserUnNomVideRenvoie400() throws Exception {
        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
                        .content(json("", "anonyme@univ.ma")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Le nom est obligatoire"));
    }

    @Test
    void refuserUnEmailInvalideRenvoie400() throws Exception {
        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Karim", "pas-un-email")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void consulterUnEtudiantInexistantRenvoie404() throws Exception {
        mvc.perform(get("/api/etudiants/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rechercherParNom() throws Exception {
        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
                .content(json("Sara Alaoui", "sara@univ.ma")));
        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
                .content(json("Karim Bennani", "karim@univ.ma")));

        mvc.perform(get("/api/etudiants").param("nom", "karim"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("Karim Bennani"));
    }

    @Test
    void supprimerUnEtudiantRenvoie204() throws Exception {
        String reponse = mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Sara Alaoui", "sara@univ.ma")))
                .andReturn().getResponse().getContentAsString();
        String id = reponse.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(delete("/api/etudiants/" + id))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/etudiants/" + id))
                .andExpect(status().isNotFound());
    }
}
