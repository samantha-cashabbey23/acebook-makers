package com.makersacademy.acebook.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.jpa.repository.Query;
import com.makersacademy.acebook.model.Chat;

public interface ChatRepository extends CrudRepository<Chat, Long> {
    @Query("""
    SELECT c FROM Chat c WHERE
    c.member1 = ?1 AND c.member2 = ?2 OR
    c.member2 = ?1 AND c.member1 = ?2
    """)
    Chat findChatOfDM(Long userAId, Long userBId);
}
