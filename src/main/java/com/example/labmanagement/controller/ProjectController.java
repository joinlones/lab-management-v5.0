package com.example.labmanagement.controller;

import com.example.labmanagement.model.Project;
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

    public ProjectController(ProjectRepo repo) {
        this.repo = repo;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", repo.findAll());
        model.addAttribute("title", "Проекты");
        model.addAttribute("base", "/projects");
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
}
