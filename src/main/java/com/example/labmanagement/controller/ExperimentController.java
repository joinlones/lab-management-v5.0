package com.example.labmanagement.controller;

import com.example.labmanagement.model.Employee;
import com.example.labmanagement.model.Experiment;
import com.example.labmanagement.model.ExperimentStatus;
import com.example.labmanagement.repository.EmployeeRepository;
import com.example.labmanagement.repository.ExperimentRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class ExperimentController {

    private final ExperimentRepository experimentRepository;
    private final EmployeeRepository employeeRepository;

    public ExperimentController(ExperimentRepository experimentRepository,
                                EmployeeRepository employeeRepository) {
        this.experimentRepository = experimentRepository;
        this.employeeRepository = employeeRepository;
    }

    /* Список */
    @GetMapping("/experiments")
    public String list(Model model) {
        model.addAttribute("experiments", experimentRepository.findAll());
        return "list_experiments";
    }

    /* Создание — форма */
    @GetMapping("/experiments/create")
    public String createForm(Model model) {
        Experiment exp = new Experiment();
        model.addAttribute("title", "Новый эксперимент");
        model.addAttribute("experiment", exp);
        model.addAttribute("employees", employeeRepository.findAll());
        model.addAttribute("selectedIds", Collections.emptySet()); // важно
        return "form_experiment";
    }

    /* Создание — сохранение */
    @PostMapping("/experiments")
    public String create(@RequestParam String topic,
                         @RequestParam("date")
                         @DateTimeFormat(pattern = "dd.MM.yyyy") LocalDate date,
                         @RequestParam ExperimentStatus status,
                         @RequestParam(value = "responsibleIds", required = false) List<Long> responsibleIds) {

        Experiment exp = new Experiment();
        exp.setTopic(topic);
        exp.setDate(date);
        exp.setStatus(status);

        List<Employee> selected = responsibleIds == null
                ? Collections.emptyList()
                : employeeRepository.findAllById(responsibleIds);
        exp.setResponsibles(selected);

        experimentRepository.save(exp);
        return "redirect:/experiments";
    }

    /* Редактирование — форма */
    @GetMapping("/experiments/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Experiment exp = experimentRepository.findWithResponsiblesById(id)
                .orElseThrow(() -> new NoSuchElementException("Experiment not found: " + id));

        Set<Long> selectedIds = exp.getResponsibles().stream()
                .map(Employee::getId)
                .collect(Collectors.toSet());

        model.addAttribute("title", "Редактирование эксперимента");
        model.addAttribute("experiment", exp);
        model.addAttribute("employees", employeeRepository.findAll());
        model.addAttribute("selectedIds", selectedIds); // вместо .contains(emp) в шаблоне
        return "form_experiment";
    }

    /* Редактирование — сохранение */
    @PostMapping("/experiments/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam String topic,
                         @RequestParam("date")
                         @DateTimeFormat(pattern = "dd.MM.yyyy") LocalDate date,
                         @RequestParam ExperimentStatus status,
                         @RequestParam(value = "responsibleIds", required = false) List<Long> responsibleIds) {

        Experiment exp = experimentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Experiment not found: " + id));

        exp.setTopic(topic);
        exp.setDate(date);
        exp.setStatus(status);

        List<Employee> selected = responsibleIds == null
                ? Collections.emptyList()
                : employeeRepository.findAllById(responsibleIds);
        exp.setResponsibles(selected);

        experimentRepository.save(exp);
        return "redirect:/experiments";
    }

    /* Удаление — уже у вас работает, оставляю для полноты */
    @PostMapping("/experiments/{id}/delete")
    public String delete(@PathVariable Long id) {
        experimentRepository.deleteById(id);
        return "redirect:/experiments";
    }
}
