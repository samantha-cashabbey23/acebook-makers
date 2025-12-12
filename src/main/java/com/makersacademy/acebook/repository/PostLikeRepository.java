package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.PostLike;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public interface PostLikeRepository extends JpaRepository<PostLike, Long> {
    Optional<PostLike> findByUserAndPost(User user, Post post);
    int countByPost(Post post);

    @Query("SELECT pl.post.id as postId, COUNT(pl) as likeCount FROM PostLike pl GROUP BY pl.post.id")
    List<Object[]> countLikesByPost();

    default Map<Long, Long> getLikeCountsMap() {
        return countLikesByPost().stream()
                .collect(Collectors.toMap(
                        arr -> (Long) arr[0],
                        arr -> (Long) arr[1]
                ));
    }

    @Query("SELECT pl.post.id FROM PostLike pl WHERE pl.user = :user")
    List<Long> findPostIdsLikedByUser(@Param("user") User user);


    void deleteByUserAndPost(User user, Post post);
}
