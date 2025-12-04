package com.makersacademy.acebook.model;

import jakarta.persistence.*;

import lombok.Data;

import java.time.ZonedDateTime;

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

    @Column(name = "created_at")
    private ZonedDateTime createdAt;

    @Column(name = "updated_at")
    private ZonedDateTime updatedAt;

    @Column(name = "image_url")
    private String imageUrl;

    public Post() {
    }

    public Post(String title, String content, String imageUrl) {
        this.title = (title == null || title.isBlank()) ? "Untitled" : title;
        this.content = content;
        this.imageUrl = imageUrl;
        this.createdAt = ZonedDateTime.now();
        this.updatedAt = ZonedDateTime.now();
    }
}

