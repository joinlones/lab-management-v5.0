package com.example.labmanagement.repo;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.labmanagement.model.Experiment;
public interface ExperimentRepo extends JpaRepository<Experiment, Long> {}
