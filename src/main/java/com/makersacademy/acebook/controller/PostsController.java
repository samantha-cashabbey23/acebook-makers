package com.makersacademy.acebook.controller;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.time.ZonedDateTime;
import java.util.List;

@Controller
public class PostsController {

    @Autowired
    PostRepository repository;

    @Autowired
    UserRepository userRepository;

    @GetMapping("/posts")
    public String index(Model model) {
        List<Post> posts = (List<Post>) repository.findAll();
        model.addAttribute("posts", posts);
        model.addAttribute("post", new Post());
        return "posts/index";
    }

    @PostMapping("/posts")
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
        post.setCreatedAt(ZonedDateTime.now());
        post.setUpdatedAt(ZonedDateTime.now());

        Post savedPost = repository.save(post);
        return new RedirectView("/posts/" + savedPost.getId());
    }

    @GetMapping("/posts/{id}")
    public String show(@PathVariable Long id, Model model) {
        Post post = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid post Id:" + id));
        model.addAttribute("post", post);
        return "posts/show";
    }
}

