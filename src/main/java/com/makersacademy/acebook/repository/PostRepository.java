package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Post;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface PostRepository extends CrudRepository<Post, Long> {
    Iterable<Post> findByVisibilityInOrderByCreatedAtDesc(List<Integer> visibility);
//    List<Post> findAllByOrderByCreatedAtDesc();

}
