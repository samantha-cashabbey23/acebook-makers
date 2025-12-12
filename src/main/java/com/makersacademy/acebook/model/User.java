package com.makersacademy.acebook.model;
import jakarta.persistence.Entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "USERS")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "auth0_id", unique = true, nullable = false)
    private String auth0Id;

    @Column(nullable = false)
    private String name;
    private String email;
    @Column(name = "given_name", nullable = false)
    private String givenName;

    @Column(name = "family_name")
    private String familyName;

    @Column(name = "avatar_url", nullable = true)
    private String avatarUrl;

    public User(String auth0Id, String name, String givenName, String familyName, String email) {
        this.auth0Id = auth0Id;
        this.name = name;
        this.givenName= givenName;
        this.familyName = familyName;
        this.email = email;
        this.avatarUrl = "default.jpg";
    }
}
