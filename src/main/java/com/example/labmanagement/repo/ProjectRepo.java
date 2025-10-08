package com.example.labmanagement.repo;

import com.example.labmanagement.model.Project;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectRepo extends JpaRepository<Project, Long> {

    @EntityGraph(attributePaths = {"participants"})
    @Query("select distinct p from Project p left join p.participants part")
    List<Project> findAllWithParticipants();

    @Query("select p from Project p left join fetch p.participants where p.id = :id")
    Optional<Project> findByIdWithParticipants(@Param("id") Long id); // ВАЖНО: @Param
}
