package com.example.labmanagement.config;

import com.example.labmanagement.model.*;
import com.example.labmanagement.repo.EmployeeRepo;
import com.example.labmanagement.repo.ExperimentRepo;
import com.example.labmanagement.repo.ProjectRepo;
import com.example.labmanagement.repo.UserRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(UserRepo userRepo,
                               EmployeeRepo employeeRepo,
                               ProjectRepo projectRepo,
                               ExperimentRepo experimentRepo,
                               PasswordEncoder encoder) {
        return args -> {
            // --- Пользователи ---
            if (!userRepo.findByUsername("admin").isPresent()) {
                userRepo.save(new User("admin", encoder.encode("admin123"), Role.ADMIN));
            }
            if (!userRepo.findByUsername("lead").isPresent()) {
                userRepo.save(new User("lead", encoder.encode("lead123"), Role.LEAD));
            }
            if (!userRepo.findByUsername("res").isPresent()) {
                userRepo.save(new User("res", encoder.encode("res123"), Role.RESEARCHER));
            }

            // --- Сотрудники ---
            if (employeeRepo.count() == 0) {
                employeeRepo.saveAll(Arrays.asList(
                        new Employee("Иван Петров", "Биохимик"),
                        new Employee("Анна Сидорова", "Лаборант"),
                        new Employee("Дмитрий Орлов", "Инженер"),
                        new Employee("София Смирнова", "Исследователь"),
                        new Employee("Павел Иванов", "Техник"),
                        new Employee("Мария Кузнецова", "Аналитик"),
                        new Employee("Алексей Воронов", "Разработчик"),
                        new Employee("Елена Лебедева", "Стажёр")
                ));
            }

            // --- Проекты ---
            if (projectRepo.count() == 0) {
                projectRepo.saveAll(Arrays.asList(
                        new Project("Genome Study", "Секвенирование образцов"),
                        new Project("AI Microscopy", "Распознавание изображений"),
                        new Project("PCR 2.0", "Оптимизация протокола"),
                        new Project("Toxicology Bench", "Аналитика проб"),
                        new Project("Lab ERP", "Учёт реактивов")
                ));
            }

            // --- Эксперименты ---
            if (experimentRepo.count() == 0) {
                Experiment e1  = new Experiment("PCR run #1",      Experiment.Status.COMPLETED);
                Experiment e2  = new Experiment("Cell culture A",   Experiment.Status.IN_PROGRESS);
                Experiment e3  = new Experiment("Western blot B",   Experiment.Status.FAILED);
                Experiment e4  = new Experiment("ELISA C",          Experiment.Status.QUEUED);
                Experiment e5  = new Experiment("Microscopy D",     Experiment.Status.IN_PROGRESS);
                Experiment e6  = new Experiment("Spectrometry E",   Experiment.Status.COMPLETED);
                Experiment e7  = new Experiment("Toxicity F",       Experiment.Status.QUEUED);
                Experiment e8  = new Experiment("DNA extraction G", Experiment.Status.COMPLETED);
                Experiment e9  = new Experiment("RNA cleanup H",    Experiment.Status.IN_PROGRESS);
                Experiment e10 = new Experiment("Buffer test I",    Experiment.Status.QUEUED);
                Experiment e11 = new Experiment("QC plate J",       Experiment.Status.COMPLETED);
                Experiment e12 = new Experiment("Calibration K",    Experiment.Status.IN_PROGRESS);

                LocalDate today = LocalDate.now();
                e1.setDate(today.minusDays(14));
                e2.setDate(today.minusDays(7));
                e3.setDate(today.minusDays(5));
                e4.setDate(today.plusDays(1));
                e5.setDate(today.minusDays(2));
                e6.setDate(today.minusDays(20));
                e7.setDate(today.plusDays(3));
                e8.setDate(today.minusDays(9));
                e9.setDate(today.minusDays(1));
                e10.setDate(today.plusDays(5));
                e11.setDate(today.minusDays(30));
                e12.setDate(today);

                // без 'var' и без Optional.isEmpty()
                List<Employee> all = employeeRepo.findAll();
                if (all != null && !all.isEmpty()) {
                    Employee any = all.get(0);
                    e1.getResponsibles().add(any);
                    e2.getResponsibles().add(any);
                }

                experimentRepo.saveAll(Arrays.asList(
                        e1, e2, e3, e4, e5, e6, e7, e8, e9, e10, e11, e12
                ));
            }
        };
    }
}
