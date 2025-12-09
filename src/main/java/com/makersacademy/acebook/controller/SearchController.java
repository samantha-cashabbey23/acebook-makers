package com.makersacademy.acebook.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

import java.util.List;

import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.model.User;

@Controller
public class SearchController {

    private final UserRepository userRepository;

    public SearchController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/search")
    public String search(@RequestParam String searchTerm, Model model) {

        // Query database (adjust method name to match your repo)
        List<String> names = userRepository
                .findByGivenNameContainingIgnoreCase(searchTerm)
                .stream()
                .map(User::getName)
                .toList();

        model.addAttribute("searchTerm", searchTerm);
        model.addAttribute("names", names);

        return "search-results";
    }
}

