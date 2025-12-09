package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.CommentLike;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentLikeRepository;
import com.makersacademy.acebook.repository.CommentRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.security.Principal;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

@Controller
public class CommentsController {
    @Autowired
    CommentRepository commentRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommentLikeRepository commentLikeRepository;

    @PostMapping("/comments/{id}/like")
    @ResponseBody
    public Map<String, Object> likeComment(@PathVariable Long id, Principal principal) {
        Comment comment = commentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid comment id"));
        User currentUser = userRepository.findUserByAuth0Id(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<CommentLike> existingLike = commentLikeRepository.findByUserAndComment(Optional.ofNullable(currentUser), comment);

        if (existingLike.isPresent()) {
            commentLikeRepository.delete(existingLike.get());
        } else {
            CommentLike like = new CommentLike();
            like.setUser(currentUser);
            like.setComment(comment);
            commentLikeRepository.save(like);
        }

        int likeCount = commentLikeRepository.countByComment(comment);
        Map<String, Object> response = new HashMap<>();

        response.put("newLikeCount", likeCount);
        response.put("success", true);
        return response;
    }

    // Delete a comment (respond with JSON status)
    // Delete a comment (respond with JSON status)
    @PostMapping("/comments/{id}/delete")
    @ResponseBody
    public Map<String, Object> deleteComment(@PathVariable Long id, Principal principal) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid comment id"));
        User currentUser = userRepository.findUserByAuth0Id(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> response = new HashMap<>();
        if (currentUser.getAuth0Id().equals(comment.getUser().getAuth0Id())) {
            commentRepository.delete(comment);
            response.put("success", true);
            response.put("id", id);
            return response;
        }
        response.put("success", false);
        response.put("error", "Unauthorized");
        return response;
    }
}
