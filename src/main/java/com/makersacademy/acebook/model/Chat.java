package com.makersacademy.acebook.model;



import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="chats")
@Data
@NoArgsConstructor
public class Chat {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(name="member_1")
    private Long member1;

    @Column(name="member_2")
    private Long member2;
    
    public Chat(Long member1, Long member2) {
        this.member1 = member1;
        this.member2 = member2;
    }
}
