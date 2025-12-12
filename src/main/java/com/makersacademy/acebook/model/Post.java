package com.makersacademy.acebook.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "POSTS")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User author;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<PostLike> postLikes = new HashSet<>();

    @Column(name = "image_url")
    private String imageUrl;

    @Column(nullable = false)
    private Integer visibility;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public Post() {
        this.visibility = 0; // Default to Private
    }

    public Post(String title, String content, String imageUrl) {
        this.title = (title == null || title.isBlank()) ? "Untitled" : title;
        this.content = content;
        this.imageUrl = imageUrl;
        this.visibility = 0; // Default to Private
    }

    public Post(String title, String content, String imageUrl, Integer visibility) {
        this.title = (title == null || title.isBlank()) ? "Untitled" : title;
        this.content = content;
        this.imageUrl = imageUrl;
        this.visibility = visibility;
    }
}