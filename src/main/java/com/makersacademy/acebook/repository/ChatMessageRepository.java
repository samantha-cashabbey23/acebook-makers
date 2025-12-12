package com.makersacademy.acebook.repository;

import org.springframework.data.repository.CrudRepository;
import com.makersacademy.acebook.model.ChatMessage;

public interface ChatMessageRepository extends CrudRepository<ChatMessage, Long> {
    Iterable<ChatMessage> findChatMessagesByChatIdOrderBySentAtAsc(Long chatId);
}
