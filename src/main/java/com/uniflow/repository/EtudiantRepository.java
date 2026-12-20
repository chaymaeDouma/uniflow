package com.uniflow.repository;

import com.uniflow.model.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    List<Etudiant> findByNomContainingIgnoreCase(String nom);

    @Query("select i.etudiant from Inscription i where i.formation.id = :formationId")
    List<Etudiant> findByFormationId(@Param("formationId") Long formationId);
}
