package com.example.labmanagement.config;

import com.example.labmanagement.model.*;
import com.example.labmanagement.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(UserRepo userRepo,
                               EmployeeRepo employeeRepo,
                               ProjectRepo projectRepo,
                               ExperimentRepo experimentRepo,
                               PasswordEncoder encoder) {
        return args -> {
            // --- ✅ Пользователи ---
            if (!userRepo.findByUsername("admin").isPresent()) {
                userRepo.save(new User("admin", encoder.encode("admin123"), Role.ADMIN));
            }
            if (!userRepo.findByUsername("lead").isPresent()) {
                userRepo.save(new User("lead", encoder.encode("lead123"), Role.LEAD));
            }
            if (!userRepo.findByUsername("res").isPresent()) {
                userRepo.save(new User("res", encoder.encode("res123"), Role.RESEARCHER));
            }

            // --- 👥 Сотрудники ---
            if (employeeRepo.count() == 0) {
                employeeRepo.save(new Employee("Иван Петров", "Биохимик"));
                employeeRepo.save(new Employee("Анна Сидорова", "Лаборант"));
                employeeRepo.save(new Employee("Дмитрий Орлов", "Инженер"));
                employeeRepo.save(new Employee("София Смирнова", "Исследователь"));
                employeeRepo.save(new Employee("Павел Иванов", "Техник"));
                employeeRepo.save(new Employee("Мария Кузнецова", "Аналитик"));
                employeeRepo.save(new Employee("Алексей Воронов", "Разработчик"));
                employeeRepo.save(new Employee("Елена Лебедева", "Стажёр"));
            }

            // --- 📂 Проекты ---
            if (projectRepo.count() == 0) {
                projectRepo.save(new Project("Genome Study", "Секвенирование образцов"));
                projectRepo.save(new Project("AI Microscopy", "Распознавание изображений"));
                projectRepo.save(new Project("PCR 2.0", "Оптимизация протокола"));
                projectRepo.save(new Project("Toxicology Bench", "Аналитика проб"));
                projectRepo.save(new Project("Lab ERP", "Учёт реактивов"));
            }

            // --- 🔬 Эксперименты ---
            if (experimentRepo.count() == 0) {
                experimentRepo.save(new Experiment("PCR run #1", "COMPLETED"));
                experimentRepo.save(new Experiment("Cell culture A", "IN_PROGRESS"));
                experimentRepo.save(new Experiment("Western blot B", "FAILED"));
                experimentRepo.save(new Experiment("ELISA C", "QUEUED"));
                experimentRepo.save(new Experiment("Microscopy D", "IN_PROGRESS"));
                experimentRepo.save(new Experiment("Spectrometry E", "COMPLETED"));
                experimentRepo.save(new Experiment("Toxicity F", "QUEUED"));
                experimentRepo.save(new Experiment("DNA extraction G", "COMPLETED"));
                experimentRepo.save(new Experiment("RNA cleanup H", "IN_PROGRESS"));
                experimentRepo.save(new Experiment("Buffer test I", "QUEUED"));
                experimentRepo.save(new Experiment("QC plate J", "COMPLETED"));
                experimentRepo.save(new Experiment("Calibration K", "IN_PROGRESS"));
            }
        };
    }
}
