package com.foodwaste.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String restaurantName;

    private String restaurantAddress;
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.role == null) this.role = Role.ADMIN;
    }

    public enum Role { ADMIN, STAFF }

    // ── Getters ──
    public Long getId()                  { return id; }
    public String getFullName()          { return fullName; }
    public String getEmail()             { return email; }
    public String getPassword()          { return password; }
    public String getRestaurantName()    { return restaurantName; }
    public String getRestaurantAddress() { return restaurantAddress; }
    public String getPhone()             { return phone; }
    public Role getRole()                { return role; }
    public LocalDateTime getCreatedAt()  { return createdAt; }

    // ── Setters ──
    public void setId(Long id)                           { this.id = id; }
    public void setFullName(String fullName)             { this.fullName = fullName; }
    public void setEmail(String email)                   { this.email = email; }
    public void setPassword(String password)             { this.password = password; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }
    public void setRestaurantAddress(String v)           { this.restaurantAddress = v; }
    public void setPhone(String phone)                   { this.phone = phone; }
    public void setRole(Role role)                       { this.role = role; }
    public void setCreatedAt(LocalDateTime v)            { this.createdAt = v; }
}