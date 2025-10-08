package com.example.labmanagement.controller;

import com.example.labmanagement.model.Project;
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
        // findAllWithParticipants() подгружает участников (см. ProjectRepo ниже)
        model.addAttribute("items", repo.findAllWithParticipants());
        model.addAttribute("title", "Проекты");
        model.addAttribute("base", "/projects");
        // Раньше пытались employeeRepo.findByRole(...), но у Employee нет поля role → берём всех
        model.addAttribute("researchers", employeeRepo.findAll());
        return "projects";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("item", new Project());
        model.addAttribute("title", "Новый проект");
        // список сотрудников для выбора участников
        model.addAttribute("researchers", employeeRepo.findAll());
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
        Project p = repo.findByIdWithParticipants(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + id));
        model.addAttribute("item", p);
        model.addAttribute("title", "Редактирование проекта");
        model.addAttribute("researchers", employeeRepo.findAll());
        return "form_project";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Long id,
                         @Valid @ModelAttribute("item") Project form,
                         BindingResult br) {
        if (br.hasErrors()) return "form_project";

        Project stored = repo.findByIdWithParticipants(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + id));

        stored.setName(form.getName());
        stored.setDescription(form.getDescription());
        stored.setStartDate(form.getStartDate());
        stored.setEndDate(form.getEndDate());
        // если у Project есть ManyToMany participants — скопируй из формы:
        stored.setParticipants(form.getParticipants());

        repo.save(stored);
        return "redirect:/projects";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        repo.deleteById(id);
        return "redirect:/projects";
    }
}
