package com.example.labmanagement.controller;

import com.example.labmanagement.model.Employee;
import com.example.labmanagement.model.Project;
import com.example.labmanagement.model.Role;
import com.example.labmanagement.repo.EmployeeRepo;
import com.example.labmanagement.repo.ProjectRepo;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectRepo projectRepo;
    private final EmployeeRepo employeeRepo;

    public ProjectController(ProjectRepo projectRepo, EmployeeRepo employeeRepo) {
        this.projectRepo = projectRepo;
        this.employeeRepo = employeeRepo;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", projectRepo.findAllWithParticipants());
        model.addAttribute("base", "/projects");

        List<Employee> researchers = employeeRepo.findAll().stream()
                .filter(e -> e.getRole() == Role.RESEARCHER)
                .collect(Collectors.toList());
        model.addAttribute("researchers", researchers);

        model.addAttribute("title", "Проекты");
        return "projects";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("item", new Project());
        model.addAttribute("base", "/projects");
        model.addAttribute("title", "Новый проект");
        return "form_project";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("item") Project item, RedirectAttributes ra) {
        if (item.getParticipants() == null) {
            item.setParticipants(new HashSet<>());
        }
        projectRepo.save(item);
        ra.addFlashAttribute("msg", "Проект создан");
        return "redirect:/projects";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        Project p = projectRepo.findByIdWithParticipants(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + id));
        model.addAttribute("item", p);
        model.addAttribute("base", "/projects");
        model.addAttribute("title", "Редактирование проекта");
        return "form_project";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Long id,
                         @Valid @ModelAttribute("item") Project form,
                         RedirectAttributes ra) {

        Project stored = projectRepo.findByIdWithParticipants(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + id));

        stored.setName(form.getName());
        stored.setGoal(form.getGoal());
        stored.setDescription(form.getDescription());
        stored.setStartDate(form.getStartDate());
        stored.setEndDate(form.getEndDate());

        projectRepo.save(stored);
        ra.addFlashAttribute("msg", "Проект обновлён");
        return "redirect:/projects";
    }

    @PostMapping("/{id}/assign")
    public String assign(@PathVariable("id") Long id,
                         @RequestParam("researcherId") Long researcherId,
                         RedirectAttributes ra) {
        Project p = projectRepo.findByIdWithParticipants(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + id));
        Employee r = employeeRepo.findById(researcherId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + researcherId));

        if (p.getParticipants() == null) {
            p.setParticipants(new HashSet<>());
        }
        p.getParticipants().add(r);
        projectRepo.save(p);

        ra.addFlashAttribute("msg", "Сотрудник назначен");
        return "redirect:/projects";
    }

    @PostMapping("/{id}/participants/{employeeId}/remove")
    public String removeParticipant(@PathVariable("id") Long id,
                                    @PathVariable("employeeId") Long employeeId,
                                    RedirectAttributes ra) {
        Project p = projectRepo.findByIdWithParticipants(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + id));
        p.getParticipants().removeIf(e -> e.getId().equals(employeeId));
        projectRepo.save(p);
        ra.addFlashAttribute("msg", "Сотрудник убран из проекта");
        return "redirect:/projects";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes ra) {
        projectRepo.deleteById(id);
        ra.addFlashAttribute("msg", "Проект удалён");
        return "redirect:/projects";
    }
}
