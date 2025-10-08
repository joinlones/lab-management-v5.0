package com.example.labmanagement.repo;

import com.example.labmanagement.model.Experiment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ExperimentRepo extends JpaRepository<Experiment, Long> {

    // Грузим ответственных сразу (fetch) и сортируем по дате, затем по id
    @Query("select distinct e " +
            "from Experiment e " +
            "left join fetch e.responsibles r " +
            "order by e.date desc, e.id desc")
    List<Experiment> findAllWithResponsibles();
}
