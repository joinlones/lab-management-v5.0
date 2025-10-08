package com.example.labmanagement.repo;

import com.example.labmanagement.model.Experiment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExperimentRepo extends JpaRepository<Experiment, Long> {

    /** Подгружаем responsibles для списка */
    @Override
    @EntityGraph(attributePaths = "responsibles")
    List<Experiment> findAll();

    /** Подгружаем responsibles для формы редактирования */
    @Override
    @EntityGraph(attributePaths = "responsibles")
    Optional<Experiment> findById(Long id);
}
