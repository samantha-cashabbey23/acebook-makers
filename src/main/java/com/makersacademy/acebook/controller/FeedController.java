package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.nimbusds.oauth2.sdk.RequestObjectPOSTSuccessResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;
import java.util.List;

@Controller
public class FeedController {
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public FeedController(PostRepository postRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }
//    @Autowired
//    PostRepository repository;
//    UserRepository userRepository;

    @GetMapping("/feed")
    public String index(Model model, Authentication authentication) {
        String email = authentication.getName();
        //User currentUser = userRepository.findUserByEmail(email);
        List<Integer> visible = List.of(1,2);
        Iterable<Post> posts = postRepository.findByVisibilityInOrderByCreatedAtDesc(visible);
        model.addAttribute("posts", posts);
        model.addAttribute("post", new Post());
        return "posts/index";
    }

}
