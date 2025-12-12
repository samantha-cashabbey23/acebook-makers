package com.makersacademy.acebook.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.jpa.repository.Query;
import com.makersacademy.acebook.model.Chat;
import java.util.Optional;

public interface ChatRepository extends CrudRepository<Chat, Long> {
    @Query("""
    SELECT c FROM Chat c WHERE
    c.member1 = :userAId AND c.member2 = :userBId
    """)
    Optional<Chat> findChatOfDM(Long userAId, Long userBId);
}
