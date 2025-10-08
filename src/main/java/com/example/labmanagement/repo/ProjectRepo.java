package com.example.labmanagement.repo;

import com.example.labmanagement.model.Project;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProjectRepo extends JpaRepository<Project, Long> {

    // Список проектов вместе с участниками
    @EntityGraph(attributePaths = {"participants"})
    @Query("select p from Project p")
    List<Project> findAllWithParticipants();

    // Один проект вместе с участниками (для формы редактирования)
    @EntityGraph(attributePaths = {"participants"})
    @Query("select p from Project p where p.id = :id")
    Optional<Project> findByIdWithParticipants(Long id);
}
