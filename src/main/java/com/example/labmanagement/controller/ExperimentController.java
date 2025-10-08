package com.example.labmanagement.controller;

import com.example.labmanagement.model.Experiment;
import com.example.labmanagement.repo.ExperimentRepo;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/experiments")
public class ExperimentController {

    private final ExperimentRepo repo;

    // Если нужен выпадающий список статусов — зададим как строки:
    private static final String[] STATUSES = {
            "QUEUED", "IN_PROGRESS", "COMPLETED", "FAILED"
    };

    public ExperimentController(ExperimentRepo repo) {
        this.repo = repo;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", repo.findAll());
        model.addAttribute("title", "Эксперименты");
        model.addAttribute("base", "/experiments");
        return "experiments";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("item", new Experiment());
        model.addAttribute("statuses", STATUSES);
        model.addAttribute("title", "Новый эксперимент");
        return "form_experiment";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("item") Experiment e,
                         BindingResult br,
                         Model model) {
        if (br.hasErrors()) {
            model.addAttribute("statuses", STATUSES);
            model.addAttribute("title", "Новый эксперимент");
            return "form_experiment";
        }
        repo.save(e);
        return "redirect:/experiments";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        Experiment e = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Experiment not found: " + id));
        model.addAttribute("item", e);
        model.addAttribute("statuses", STATUSES);
        model.addAttribute("title", "Редактирование эксперимента");
        return "form_experiment";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Long id,
                         @Valid @ModelAttribute("item") Experiment e,
                         BindingResult br,
                         Model model) {
        if (br.hasErrors()) {
            model.addAttribute("statuses", STATUSES);
            model.addAttribute("title", "Редактирование эксперимента");
            return "form_experiment";
        }
        e.setId(id);
        repo.save(e);
        return "redirect:/experiments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        repo.deleteById(id);
        return "redirect:/experiments";
    }
}
