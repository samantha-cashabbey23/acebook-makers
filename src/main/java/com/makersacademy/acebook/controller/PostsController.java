package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.PostLike;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
import com.makersacademy.acebook.repository.PostLikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.HashMap;
import java.util.Map;

@Controller
public class PostsController {

    @Autowired
    PostRepository repository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    CommentRepository commentRepository;

    @Autowired
    PostLikeRepository postLikeRepository;

    // Create a new post
    @PostMapping("/feed")
    public RedirectView create(@ModelAttribute Post post,
                               @AuthenticationPrincipal OAuth2User principal) {

        String auth0Id = principal.getAttribute("sub");
        String name = principal.getAttribute("name");
        String email = principal.getAttribute("email");
        String givenName = principal.getAttribute("given_name");
        String familyName = principal.getAttribute("family_name");

        User user = userRepository.findUserByAuth0Id(auth0Id)
                .orElseGet(() -> userRepository.save(
                        new User(auth0Id, name, givenName, familyName, email)));

        post.setAuthor(user);
        Post savedPost = repository.save(post);

        return new RedirectView("/feed/" + savedPost.getId());
    }

    // Show a single post
    @GetMapping("/feed/{id}")
    public String show(@PathVariable Long id,
                       Model model,
                       @AuthenticationPrincipal OAuth2User principal) {

        String auth0Id = principal.getAttribute("sub");

        Post post = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid post Id:" + id));

        Iterable<Comment> comments = commentRepository.findAllByPostId(id);

        Map<Long, Long> likeCountsMapLong = postLikeRepository.getLikeCountsMap();
        Map<Long, Integer> likeCountsMap = new HashMap<>();
        likeCountsMap.put(post.getId(),
                likeCountsMapLong.getOrDefault(post.getId(), 0L).intValue());

        User currentUser = userRepository.findUserByAuth0Id(auth0Id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        int postLikeCount = postLikeRepository.countByPost(post);
        boolean userLikedThisPost =
                postLikeRepository.findByUserAndPost(currentUser, post).isPresent();

        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("likeCountsMap", likeCountsMap);
        model.addAttribute("postLikeCount", postLikeCount);
        model.addAttribute("userLikedThisPost", userLikedThisPost);

        return "posts/show";
    }

    // Add comment via AJAX
    @PostMapping("/feed/{id}/newComment")
    @ResponseBody
    public Comment submitComment(@PathVariable Long id,
                                 @RequestBody Comment comment,
                                 @AuthenticationPrincipal OAuth2User principal) {

        String auth0Id = principal.getAttribute("sub");

        User user = userRepository.findUserByAuth0Id(auth0Id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Post post = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        comment.setPost(post);
        comment.setUser(user);

        return commentRepository.save(comment);
    }

    // Like / Unlike a post
    @PostMapping("/feed/{id}/like")
    @ResponseBody
    public int likeOrUnlike(@PathVariable Long id,
                            @AuthenticationPrincipal OAuth2User principal) {

        String auth0Id = principal.getAttribute("sub");

        User user = userRepository.findUserByAuth0Id(auth0Id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Post post = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        return postLikeRepository.findByUserAndPost(user, post)
                .map(existingLike -> {
                    postLikeRepository.delete(existingLike);
                    return postLikeRepository.countByPost(post);
                })
                .orElseGet(() -> {
                    PostLike newLike = new PostLike();
                    newLike.setUser(user);
                    newLike.setPost(post);
                    postLikeRepository.save(newLike);
                    return postLikeRepository.countByPost(post);
                });
    }
}
