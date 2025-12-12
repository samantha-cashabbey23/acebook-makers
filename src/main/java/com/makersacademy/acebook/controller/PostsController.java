package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.PostLikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;
import com.makersacademy.acebook.model.PostLike;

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

//    @GetMapping("/feed")
//    public String index(Model model, @AuthenticationPrincipal OAuth2User principal) {
//        Iterable<Post> posts = repository.findAllWithLikes();
//        model.addAttribute("posts", posts);
//        model.addAttribute("post", new Post());
//
//        // Compute like counts for all posts with a single query
//        Map<Long, Long> likeCountsMapLong = postLikeRepository.getLikeCountsMap();
//        Map<Long, Integer> likeCountsMap = new HashMap<>();
//        for (Post post : posts) {
//            likeCountsMap.put(post.getId(), likeCountsMapLong.getOrDefault(post.getId(), 0L).intValue());
//        }
//        model.addAttribute("likeCountsMap", likeCountsMap);
//
//        // Compute userLikesMap only if user is authenticated
//        if (principal != null) {
//            String auth0Id = principal.getAttribute("sub");
//            User currentUser = userRepository.findUserByAuth0Id(auth0Id)
//                    .orElse(null);
//
//            Map<Long, Boolean> userLikesMap = new HashMap<>();
//            for (Post post : posts) {
//                boolean liked = false;
//                if (currentUser != null) {
//                    liked = postLikeRepository.findByUserAndPost(currentUser, post).isPresent();
//                }
//                userLikesMap.put(post.getId(), liked);
//            }
//            model.addAttribute("userLikesMap", userLikesMap);
//            model.addAttribute("currentUser", currentUser); // for other uses
//        }
//        return "posts/index";
//    }

    // THIS NEEDS TO BE CHANGED AFTER PROFILE HAS BEEN MERGED

    @PostMapping("/feed")
    public RedirectView create(@ModelAttribute Post post,
                               @AuthenticationPrincipal OAuth2User principal) {
        String auth0Id = principal.getAttribute("sub");
        String name = principal.getAttribute("name");
        String email = principal.getAttribute("email");
        String givenName = principal.getAttribute("given_name");
        String familyName = principal.getAttribute("family_name");

        // Find or create the user
        User user = userRepository.findUserByAuth0Id(auth0Id)
                .orElseGet(() -> userRepository.save(
                        new User(auth0Id, name, givenName, familyName, email)));

        // Attach user to post
        post.setAuthor(user);

        Post savedPost = repository.save(post);
        return new RedirectView("/feed/" + savedPost.getId());
    }

    @GetMapping("/feed/{id}")
    public String show(@PathVariable Long id, Model model, @AuthenticationPrincipal OAuth2User principal) {
        String auth0Id = principal.getAttribute("sub");
        Post post = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid post Id:" + id));
        Iterable<Comment> comments = commentRepository.findAllByPostId(id);

        // Provide canonical like counts for this single post
        Map<Long, Long> likeCountsMapLong = postLikeRepository.getLikeCountsMap();
        Map<Long, Integer> likeCountsMap = new HashMap<>();
        likeCountsMap.put(post.getId(), likeCountsMapLong.getOrDefault(post.getId(), 0L).intValue());
        model.addAttribute("likeCountsMap", likeCountsMap);



        User currentUser = userRepository.findUserByAuth0Id(auth0Id)
                        .orElseThrow(() -> new IllegalArgumentException("User not found"));

        int postLikeCount = postLikeRepository.countByPost(post);
        boolean userLikedThisPost = postLikeRepository.findByUserAndPost(currentUser, post).isPresent();
        model.addAttribute("postLikeCount", postLikeCount);
        model.addAttribute("userLikedThisPost", userLikedThisPost);

        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        model.addAttribute("currentUser", currentUser);
        return "posts/show";
    }

    // Add comment via AJAX and return comment JSON
    @PostMapping("/feed/{id}/newComment")
    @ResponseBody
    public Comment submitComment(@PathVariable Long id, @RequestBody Comment comment, @AuthenticationPrincipal OAuth2User principal){
        String auth0Id = principal.getAttribute("sub");
        User user = userRepository.findUserByAuth0Id(auth0Id)
                        .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Post post = repository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Post not found"));
        comment.setPost(post);
        comment.setUser(user);

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", user.getId());
        userMap.put("name", user.getName());
        userMap.put("avatarUrl", user.getAvatarUrl());


        return commentRepository.save(comment);
    }

}

    @PostMapping("/feed/{id}/like")
    @ResponseBody
    public int likeOrUnlike(@PathVariable Long id, @AuthenticationPrincipal OAuth2User principal) {
        String auth0Id = principal.getAttribute("sub");
        User user = userRepository.findUserByAuth0Id(auth0Id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Post post = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        // Toggle like
        return postLikeRepository.findByUserAndPost(user, post)
                .map(existingLike -> {
                    postLikeRepository.delete(existingLike);            // UNLIKE
                    return postLikeRepository.countByPost(post);
                })
                .orElseGet(() -> {
                    PostLike newLike = new PostLike();                 // LIKE
                    newLike.setUser(user);
                    newLike.setPost(post);
                    postLikeRepository.save(newLike);
                    return postLikeRepository.countByPost(post);
                });

    }

}
