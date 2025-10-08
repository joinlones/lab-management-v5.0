package com.example.labmanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String fullName;

    private String position;

    // NEW: роль сотрудника (используется для доступа и фильтрации)
    @Enumerated(EnumType.STRING)
    private Role role = Role.RESEARCHER;

    // NEW: связанный аккаунт (опционально)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User account;

    public Employee() {}
    public Employee(String fullName, String position) {
        this.fullName = fullName;
        this.position = position;
    }

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public User getAccount() { return account; }
    public void setAccount(User account) { this.account = account; }
}
