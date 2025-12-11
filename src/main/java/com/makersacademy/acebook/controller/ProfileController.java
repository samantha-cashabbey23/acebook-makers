package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Friend;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.FriendRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.FriendshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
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
    @Autowired
    private FriendshipService friendshipService;

    @GetMapping("/profile")
    public String getOwnProfile(Model model, @AuthenticationPrincipal OAuth2User principal) {
        String auth0Id = principal.getAttribute("sub");
        User user = userRepository.findUserByAuth0Id(auth0Id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        model.addAttribute("user",user);
        List<User> friends = friendshipService.getFriendsForUser(user.getId());
        model.addAttribute("friends", friends);

        Iterable<Post> posts = postRepository.findByAuthorOrderByCreatedAtDesc(user);
        model.addAttribute("posts", posts);
        model.addAttribute("isCurrentUser", true);
        return "profiles/profile";
    }

    @GetMapping("/profile/{id}")
    public String getProfile(@PathVariable Long id, Model model, @AuthenticationPrincipal OAuth2User principal){
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isEmpty()) {
            return "error/404";
        }

        User user = userOptional.get();
        model.addAttribute("user",user);

        List<User> friends = friendshipService.getFriendsForUser(user.getId());
        model.addAttribute("friends", friends);

        var posts = postRepository.findByAuthorOrderByCreatedAtDesc(user);
        model.addAttribute("posts", posts);

        boolean areFriends = friendshipService.areFriends(user, userOptional.get());
        model.addAttribute("areFriends", areFriends);

        User currentUser = userRepository.findUserByAuth0Id(principal.getAttribute("sub"))
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean hasPendingRequest = friendshipService.isPending(user, currentUser);
        model.addAttribute("hasPendingRequest", hasPendingRequest);

        model.addAttribute("isCurrentUser", user.getId().equals(currentUser.getId()));
        return "profiles/profile";
    }
}
