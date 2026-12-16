package com.codewithfriends.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "users")
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    public AppUser() {}

    public UUID getId() { return id };
    public void setId(UUID id) { this.id = id };
    public String getEmail() { return email };
    public void setEmail(String email) { this.email = email };
}
