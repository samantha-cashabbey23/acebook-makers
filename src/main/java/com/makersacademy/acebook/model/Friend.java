package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "friends")
public class Friend {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_a", referencedColumnName = "id")
    private User userA ;

    @ManyToOne
    @JoinColumn(name = "user_b", referencedColumnName = "id")
    private User userB;

    private Integer status;
}
