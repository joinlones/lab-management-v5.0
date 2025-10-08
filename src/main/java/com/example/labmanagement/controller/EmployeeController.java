package com.example.labmanagement.controller;

import com.example.labmanagement.model.Employee;
import com.example.labmanagement.repo.EmployeeRepo;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeRepo repo;

    public EmployeeController(EmployeeRepo repo) {
        this.repo = repo;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", repo.findAll());
        model.addAttribute("title", "Сотрудники");
        model.addAttribute("base", "/employees");
        return "employees";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("item", new Employee());
        model.addAttribute("entity", "employee");
        model.addAttribute("title", "Новый сотрудник");
        model.addAttribute("base", "/employees");              // для кнопки "Отмена"
        model.addAttribute("action", "/employees/create");     // куда шлём POST
        return "form_employee";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("item") Employee e, BindingResult br, Model model) {
        if (br.hasErrors()) {
            model.addAttribute("title", "Новый сотрудник");
            model.addAttribute("base", "/employees");
            model.addAttribute("action", "/employees/create");
            return "form_employee";
        }
        repo.save(e);
        return "redirect:/employees";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("item", repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + id)));
        model.addAttribute("entity", "employee");
        model.addAttribute("title", "Редактирование сотрудника");
        model.addAttribute("base", "/employees");                    // для "Отмена"
        model.addAttribute("action", "/employees/" + id + "/edit");  // куда шлём POST
        return "form_employee";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Long id,
                         @Valid @ModelAttribute("item") Employee e,
                         BindingResult br,
                         Model model) {
        if (br.hasErrors()) {
            model.addAttribute("title", "Редактирование сотрудника");
            model.addAttribute("base", "/employees");
            model.addAttribute("action", "/employees/" + id + "/edit");
            return "form_employee";
        }
        e.setId(id);
        repo.save(e);
        return "redirect:/employees";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        repo.deleteById(id);
        return "redirect:/employees";
    }
}
