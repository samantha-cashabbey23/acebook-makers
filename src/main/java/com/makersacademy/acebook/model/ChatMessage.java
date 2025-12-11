package com.makersacademy.acebook.model;

import java.util.Date;
import java.lang.Integer;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Data;


@Entity
@Table(name="messages")
@Data
public class ChatMessage {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer id;

    // TODO: switch to JoinColumn when we know how to specify the target table
    @Column(name = "sender_id")
    private Integer senderId;

    @Column(name = "sent_at")
    private Date sentAt;

    // TODO: switch to JoinColumn when we know how to specify the target table
    @Column(name = "chat_id", nullable = false)
    private Integer chatId;

    private String content;

    public ChatMessage() {}

    public ChatMessage(Integer senderId, Integer chatId, String content) {
        this.senderId = senderId;
        this.chatId = chatId;
        this.content = content;
    }
}
