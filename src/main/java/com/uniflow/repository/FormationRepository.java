package com.uniflow.repository;

import com.uniflow.model.Formation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FormationRepository extends JpaRepository<Formation, Long> {

    boolean existsByTitre(String titre);

    boolean existsByTitreAndIdNot(String titre, Long id);

    List<Formation> findByTitreContainingIgnoreCase(String titre);
}
