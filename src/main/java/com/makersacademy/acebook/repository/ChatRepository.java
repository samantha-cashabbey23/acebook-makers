package com.makersacademy.acebook.repository;

import org.springframework.data.repository.CrudRepository;
import com.makersacademy.acebook.model.ChatMessage;

// Please note that as most chat related queries span multiple tables, the
// scope of this repository is a bit different to the others
public interface ChatRepository extends CrudRepository<ChatMessage, Long> {
    // @Query("")
    // public findMessages
}
