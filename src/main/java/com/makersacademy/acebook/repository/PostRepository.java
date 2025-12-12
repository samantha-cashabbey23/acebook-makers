package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends CrudRepository<Post, Long> {
    Iterable<Post> findByVisibilityInOrderByCreatedAtDesc(List<Integer> visibility);
    Iterable<Post> findByAuthorOrderByCreatedAtDesc(User author);

    // user can see friends' and public posts, not their own posts
    @Query("""
    SELECT p FROM Post p
    WHERE
        p.visibility = 2
        OR (p.visibility = 1 AND p.author IN :friends)
        ORDER BY p.createdAt DESC
""")
    List<Post> getPublicFeedPosts(@Param("friends") List<User> friends);

    // Fetch all posts with their likes to avoid N+1 query problem
    @Query("SELECT DISTINCT p FROM Post p LEFT JOIN FETCH p.postLikes ORDER BY p.createdAt DESC")
    List<Post> findAllWithLikes();
}
