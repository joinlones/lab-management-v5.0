package com.example.labmanagement.repo;

import com.example.labmanagement.model.Project;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProjectRepo extends JpaRepository<Project, Long> {

    // Для страницы списка: сразу тянем участников
    @EntityGraph(attributePaths = "participants")
    @Query("select p from Project p")
    List<Project> findAllWithParticipants();

    // Для изменения состава участников: грузим проект вместе с участниками
    @EntityGraph(attributePaths = "participants")
    Optional<Project> findWithParticipantsById(Long id);
}
