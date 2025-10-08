package com.example.labmanagement.repo;

import com.example.labmanagement.model.Employee;
import com.example.labmanagement.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepo extends JpaRepository<Employee, Long> {

    // если у тебя в Employee поле role: Role
    List<Employee> findAllByRole(Role role);
}
