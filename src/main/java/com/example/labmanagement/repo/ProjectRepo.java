package com.example.labmanagement.repo;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.labmanagement.model.Project;
public interface ProjectRepo extends JpaRepository<Project, Long> {}
