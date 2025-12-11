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

        // Search only by givenName
        List<User> users = userRepository
                .findByGivenNameContainingIgnoreCase(searchTerm);

        model.addAttribute("searchTerm", searchTerm);
        model.addAttribute("users", users);

        return "search-results";
    }
}


