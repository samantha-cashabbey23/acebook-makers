package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Friend;
import com.makersacademy.acebook.model.User;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface FriendRepository extends CrudRepository<Friend, Long> {
    // Find all accepted friends for a user
    List<Friend> findByUserAAndStatus(User user, int status);
    List<Friend> findByUserBAndStatus(User user, int status);
}
