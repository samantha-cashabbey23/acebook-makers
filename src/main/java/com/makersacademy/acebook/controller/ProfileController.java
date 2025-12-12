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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;
    @Autowired
    private FriendshipService friendshipService;

    @GetMapping("/profile")
    public String getOwnProfile(Model model, @AuthenticationPrincipal OAuth2User principal,
    @RequestParam(defaultValue = "posts") String view) {
        String auth0Id = principal.getAttribute("sub");
        User user = userRepository.findUserByAuth0Id(auth0Id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        model.addAttribute("user",user);
        List<User> friends = friendshipService.getFriendsForUser(user.getId());
        model.addAttribute("friends", friends);

        Iterable<Post> posts = postRepository.findByAuthorOrderByCreatedAtDesc(user);
        model.addAttribute("posts", posts);
        model.addAttribute("isCurrentUser", true);

        model.addAttribute("availableAvatars", List.of(
                "default.jpg",
                "1.jpg",
                "2.jpg",
                "3.jpg"
        ));

        model.addAttribute("view", view);

        return "profiles/profile";
    }

    @GetMapping("/profile/{id}")
    public String getProfile(@PathVariable Long id, Model model, @AuthenticationPrincipal OAuth2User principal,
                             @RequestParam(defaultValue = "posts") String view){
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

        User currentUser = userRepository.findUserByAuth0Id(principal.getAttribute("sub"))
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean areFriends = friendshipService.areFriends(user, currentUser);
        model.addAttribute("areFriends", areFriends);

        boolean hasPendingRequest = friendshipService.isPending(user, currentUser);
        model.addAttribute("hasPendingRequest", hasPendingRequest);

        model.addAttribute("isCurrentUser", user.getId().equals(currentUser.getId()));

        model.addAttribute("availableAvatars", List.of(
                "default.jpg",
                "1.jpg",
                "2.jpg",
                "3.jpg"
        ));

        model.addAttribute("view", view);

        model.addAttribute("post", new Post());

        return "profiles/profile";
    }

    @PostMapping("/profile/change-avatar")
    public String changeAvatar(@AuthenticationPrincipal OAuth2User principal,
                               @RequestParam String avatarUrl) {
        User currentUser = userRepository.findUserByAuth0Id(principal.getAttribute("sub")).orElseThrow();
        currentUser.setAvatarUrl(avatarUrl);
        userRepository.save(currentUser);
        return "redirect:/profile/" + currentUser.getId();
    }
}
