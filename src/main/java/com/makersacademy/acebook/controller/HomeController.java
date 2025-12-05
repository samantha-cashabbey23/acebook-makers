package com.makersacademy.acebook.controller;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;
import java.util.List;


@Controller
public class HomeController {
    @Autowired
    UserRepository userRepository;

    @Autowired
    PostRepository repository;


//    @GetMapping("/")
//    public String home() {
//        return "home";   // Loads home.html
//    }


    @GetMapping("/")
    public String index(Model model) {
        Iterable<Post> posts = repository.findByVisibilityInOrderByCreatedAtDesc(Collections.singletonList(2));
        model.addAttribute("posts", posts);
        model.addAttribute("post", new Post());
        return "posts/index";
    }

}





