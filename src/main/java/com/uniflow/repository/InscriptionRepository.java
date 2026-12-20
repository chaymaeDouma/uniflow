package com.uniflow.repository;

import com.uniflow.model.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    boolean existsByEtudiantIdAndFormationId(Long etudiantId, Long formationId);

    boolean existsByEtudiantId(Long etudiantId);

    boolean existsByFormationId(Long formationId);

    List<Inscription> findByEtudiantId(Long etudiantId);

    List<Inscription> findByFormationId(Long formationId);
}
