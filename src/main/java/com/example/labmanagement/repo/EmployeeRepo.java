package com.example.labmanagement.repository;

import com.example.labmanagement.model.Experiment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExperimentRepository extends JpaRepository<Experiment, Long> {

    // Для страницы редактирования подгружаем связку responsibles
    @EntityGraph(attributePaths = "responsibles")
    Optional<Experiment> findWithResponsiblesById(Long id);
}
