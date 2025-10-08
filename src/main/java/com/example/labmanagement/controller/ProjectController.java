package com.example.labmanagement.controller;

import com.example.labmanagement.model.Employee;
import com.example.labmanagement.model.Project;
import com.example.labmanagement.model.Role;
import com.example.labmanagement.repo.EmployeeRepo;
import com.example.labmanagement.repo.ProjectRepo;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectRepo repo;
    private final EmployeeRepo employeeRepo;

    public ProjectController(ProjectRepo repo, EmployeeRepo employeeRepo) {
        this.repo = repo;
        this.employeeRepo = employeeRepo;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", repo.findAllWithParticipants());
        model.addAttribute("title", "Проекты");
        model.addAttribute("base", "/projects");
        model.addAttribute("researchers", employeeRepo.findByRole(Role.RESEARCHER));
        return "projects";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("item", new Project());
        model.addAttribute("title", "Новый проект");
        return "form_project";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("item") Project p, BindingResult br) {
        if (br.hasErrors()) return "form_project";
        repo.save(p);
        return "redirect:/projects";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        Project p = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found: " + id));
        model.addAttribute("item", p);
        model.addAttribute("title", "Редактирование проекта");
        return "form_project";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Long id,
                         @Valid @ModelAttribute("item") Project p,
                         BindingResult br) {
        if (br.hasErrors()) return "form_project";
        p.setId(id);
        repo.save(p);
        return "redirect:/projects";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        repo.deleteById(id);
        return "redirect:/projects";
    }

    // Назначить RESEARCHER на проект (ADMIN/LEAD)
    @PostMapping("/{id}/assign")
    public String assignResearcher(@PathVariable("id") Long id,
                                   @RequestParam("researcherId") Long researcherId) {

        Project p = repo.findWithParticipantsById(id)
                .orElseThrow(() -> new RuntimeException("Project not found: " + id));

        Employee e = employeeRepo.findById(researcherId)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + researcherId));

        if (e.getRole() != Role.RESEARCHER) {
            throw new IllegalArgumentException("Можно назначать только сотрудников с ролью RESEARCHER");
        }

        p.getParticipants().add(e);
        repo.save(p); // <— Вариант А: явно сохраняем
        return "redirect:/projects";
    }

    // Снять участника с проекта (ADMIN/LEAD)
    @PostMapping("/{id}/participants/{employeeId}/remove")
    public String removeResearcher(@PathVariable("id") Long id,
                                   @PathVariable("employeeId") Long employeeId) {

        Project p = repo.findWithParticipantsById(id)
                .orElseThrow(() -> new RuntimeException("Project not found: " + id));

        p.getParticipants().removeIf(emp -> emp.getId().equals(employeeId));
        repo.save(p); // <— сохраняем изменение состава
        return "redirect:/projects";
    }
}
