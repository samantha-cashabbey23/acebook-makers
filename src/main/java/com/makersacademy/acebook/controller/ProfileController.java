package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Friend;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.FriendRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FriendRepository friendRepository;

    @Autowired
    private PostRepository postRepository;

    @GetMapping("/profile/{id}")
    public String getProfile(@PathVariable Long id, Model model){
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isEmpty()) {
            return "error/404";
        }

        User user = userOptional.get();
        model.addAttribute("user",user);

        List<Friend> friendsAsA = friendRepository.findByUserAAndStatus(user, 1);
        List<Friend> friendsAsB = friendRepository.findByUserBAndStatus(user, 1);

        List<User> friends = new ArrayList<>();

        for (Friend f : friendsAsA) {
            friends.add(f.getUserB());
        }
        for (Friend f : friendsAsB) {
            friends.add(f.getUserA());
        }

        model.addAttribute("friends", friends);

        var posts = postRepository.findByAuthorOrderByCreatedAtDesc(user);
        model.addAttribute("posts", posts);

        return "profiles/profile";
    }
}
