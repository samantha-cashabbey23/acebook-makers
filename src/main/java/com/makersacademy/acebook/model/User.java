package com.makersacademy.acebook.model;


import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

import static java.lang.Boolean.TRUE;
@Data
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private boolean enabled;

    private String firstName;
    private String lastName;
    private LocalDateTime createdAt;
    private String avatarUrl;

    @Column(name = "auth0_id")
    private String auth0Id;

    public User() {
        this.enabled = true;
    }

    public User(String auth0Id) {
        this.auth0Id = auth0Id;
        this.enabled = true;
    }
}





