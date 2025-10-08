package com.example.labmanagement.repo;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.labmanagement.model.Employee;
public interface EmployeeRepo extends JpaRepository<Employee, Long> {}
