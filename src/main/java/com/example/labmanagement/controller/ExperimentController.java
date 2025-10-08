package com.example.labmanagement.controller;

import com.example.labmanagement.model.Employee;
import com.example.labmanagement.model.Experiment;
import com.example.labmanagement.repo.EmployeeRepo;
import com.example.labmanagement.repo.ExperimentRepo;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/experiments")
public class ExperimentController {

    private final ExperimentRepo experimentRepo;
    private final EmployeeRepo employeeRepo;

    public ExperimentController(ExperimentRepo experimentRepo, EmployeeRepo employeeRepo) {
        this.experimentRepo = experimentRepo;
        this.employeeRepo = employeeRepo;
    }

    // список
    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", experimentRepo.findAll()); // @EntityGraph можно оставить в репо
        model.addAttribute("title", "Эксперименты");
        return "experiments";
    }

    // страница создания
    @GetMapping("/create")
    public String createForm(Model model) {
        Experiment e = new Experiment();
        model.addAttribute("item", e); // <-- единое имя
        addCommon(model);
        model.addAttribute("title", "Новый эксперимент");
        return "form_experiment";
    }

    // сохранение нового
    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("item") Experiment item,
                         @RequestParam(value = "responsibleIds", required = false) List<Long> responsibleIds) {

        // конверсия id -> Employee
        List<Employee> resp = (responsibleIds == null)
                ? new ArrayList<>()
                : new ArrayList<>(employeeRepo.findAllById(responsibleIds));
        item.setResponsibles(resp);

        experimentRepo.save(item);
        return "redirect:/experiments";
    }

    // страница редактирования
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        Experiment exp = experimentRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Experiment not found: " + id));

        model.addAttribute("item", exp); // <-- единое имя
        addCommon(model);
        model.addAttribute("title", "Редактирование эксперимента");
        return "form_experiment";
    }

    // обновление существующего
    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Long id,
                         @Valid @ModelAttribute("item") Experiment form,
                         @RequestParam(value = "responsibleIds", required = false) List<Long> responsibleIds) {

        Experiment stored = experimentRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Experiment not found: " + id));

        stored.setName(form.getName());
        stored.setStatus(form.getStatus());
        stored.setDate(form.getDate());

        List<Employee> resp = (responsibleIds == null)
                ? new ArrayList<>()
                : new ArrayList<>(employeeRepo.findAllById(responsibleIds));
        stored.setResponsibles(resp);

        experimentRepo.save(stored);
        return "redirect:/experiments";
    }

    // удаление
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        experimentRepo.deleteById(id);
        return "redirect:/experiments";
    }

    private void addCommon(Model model) {
        model.addAttribute("employees", employeeRepo.findAll());
        model.addAttribute("statuses", Experiment.Status.values());
    }
}
