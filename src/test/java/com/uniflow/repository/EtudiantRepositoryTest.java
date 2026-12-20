package com.uniflow.repository;

import com.uniflow.model.Etudiant;
import com.uniflow.model.Formation;
import com.uniflow.model.Inscription;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests d'intégration de la couche d'accès aux données (base H2). */
@DataJpaTest
@ActiveProfiles("test")
class EtudiantRepositoryTest {

    @Autowired
    private EtudiantRepository etudiants;
    @Autowired
    private FormationRepository formations;
    @Autowired
    private InscriptionRepository inscriptions;

    @Test
    void enregistrerUnEtudiantLuiAttribueUnIdentifiant() {
        // Arrange + Act
        Etudiant etudiant = etudiants.save(new Etudiant("Sara Alaoui", "sara@univ.ma"));
        // Assert
        assertNotNull(etudiant.getId());
        assertEquals(1, etudiants.count());
    }

    @Test
    void deuxEtudiantsNePeuventPasAvoirLeMemeEmail() {
        etudiants.saveAndFlush(new Etudiant("Sara Alaoui", "sara@univ.ma"));
        assertThrows(DataIntegrityViolationException.class,
                () -> etudiants.saveAndFlush(new Etudiant("Autre Nom", "sara@univ.ma")));
    }

    @Test
    void unEtudiantSupprimeNApparaitPlusDansLaListe() {
        Etudiant etudiant = etudiants.save(new Etudiant("Sara Alaoui", "sara@univ.ma"));
        etudiants.deleteById(etudiant.getId());
        assertTrue(etudiants.findAll().isEmpty());
    }

    @Test
    void rechercherParNomIgnoreLaCasse() {
        etudiants.save(new Etudiant("Sara Alaoui", "sara@univ.ma"));
        etudiants.save(new Etudiant("Karim Bennani", "karim@univ.ma"));

        List<Etudiant> resultat = etudiants.findByNomContainingIgnoreCase("sara");

        assertEquals(1, resultat.size());
        assertEquals("Sara Alaoui", resultat.get(0).getNom());
    }

    @Test
    void rechercherLesEtudiantsDUneFormation() {
        Etudiant sara = etudiants.save(new Etudiant("Sara Alaoui", "sara@univ.ma"));
        etudiants.save(new Etudiant("Karim Bennani", "karim@univ.ma"));
        Formation devops = formations.save(new Formation("DevOps", "Chaîne CI/CD", 40));
        inscriptions.save(new Inscription(sara, devops));

        List<Etudiant> resultat = etudiants.findByFormationId(devops.getId());

        assertEquals(1, resultat.size());
        assertEquals("sara@univ.ma", resultat.get(0).getEmail());
    }

    @Test
    void unEtudiantNePeutPasEtreInscritDeuxFoisALaMemeFormation() {
        Etudiant sara = etudiants.save(new Etudiant("Sara Alaoui", "sara@univ.ma"));
        Formation devops = formations.save(new Formation("DevOps", "Chaîne CI/CD", 40));
        inscriptions.saveAndFlush(new Inscription(sara, devops));

        assertThrows(DataIntegrityViolationException.class,
                () -> inscriptions.saveAndFlush(new Inscription(sara, devops)));
    }
}
