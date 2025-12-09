package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.CommentLike;
import com.makersacademy.acebook.model.User;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface CommentLikeRepository extends CrudRepository<CommentLike, Long> {
    Optional<CommentLike> findByUserAndComment(Optional<User> currentUser, Comment comment);
    //JPA/Hibernate doesn’t immediately reload/refresh the entity
    // after changes to its relationships

    int countByComment(Comment comment);
}   //this always returns the correct count directly from the database
