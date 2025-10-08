package com.example.labmanagement.controller;

import com.example.labmanagement.repo.EmployeeRepo;
import com.example.labmanagement.repo.ProjectRepo;
import com.example.labmanagement.repo.ExperimentRepo;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final EmployeeRepo employeeRepo;
    private final ProjectRepo projectRepo;
    private final ExperimentRepo experimentRepo;

    public DashboardController(EmployeeRepo employeeRepo, ProjectRepo projectRepo, ExperimentRepo experimentRepo) {
        this.employeeRepo = employeeRepo;
        this.projectRepo = projectRepo;
        this.experimentRepo = experimentRepo;
    }

    @GetMapping("/")
    public String index(Model model, Authentication auth) {
        if (auth == null) {
            return "redirect:/login";
        }

        // Заголовок страницы для _layout
        model.addAttribute("title", "Панель управления");

        // Цифры на карточках
        model.addAttribute("experimentsCount", experimentRepo.count());
        model.addAttribute("projectsCount", projectRepo.count());
        model.addAttribute("employeesCount", employeeRepo.count());

        // Инфо о пользователе
        String role = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        model.addAttribute("role", role);
        model.addAttribute("username", auth.getName());

        return "dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
