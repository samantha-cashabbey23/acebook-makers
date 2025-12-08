package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface PostRepository extends CrudRepository<Post, Long> {
    Iterable<Post> findByVisibilityInOrderByCreatedAtDesc(List<Integer> visibility);

    @Query("""
    SELECT p FROM Post p
    WHERE
        p.author = :user
        OR p.visibility = 2
        OR (p.visibility = 1 AND p.author IN :friends)
    ORDER BY p.createdAt DESC
""")
    List<Post> getPublicFeedPosts(User user, List<User> friends);




}
