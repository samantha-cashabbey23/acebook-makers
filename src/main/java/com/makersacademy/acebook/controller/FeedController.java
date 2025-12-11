package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.model.Friend;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.repository.FriendRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.ArrayList;
import java.util.List;

@Controller
public class FeedController {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final FriendRepository friendRepository;

    public FeedController(PostRepository postRepository, UserRepository userRepository, FriendRepository friendsRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.friendRepository = friendsRepository;
    }

        //Displays public and friends' posts to the signed-in user
    @GetMapping("/feed")
    public String feed(Model model, @ModelAttribute Post post,
                               @AuthenticationPrincipal OAuth2User principal) {

        List<Post> posts;

        // not logged in
        if (principal == null) {
            posts = postRepository.getPublicFeedPosts(new ArrayList<>());
            model.addAttribute("posts", posts);
            model.addAttribute("post", new Post());
            model.addAttribute("friends", new ArrayList<>());
            return "posts/index";
        }

        // logged in
        String auth0Id = principal.getAttribute("sub");
        String name = principal.getAttribute("name");
        String email = principal.getAttribute("email");
        String givenName = principal.getAttribute("given_name");
        String familyName = principal.getAttribute("family_name");

        // Find or create the user
        User user = userRepository.findUserByAuth0Id(auth0Id)
                .orElseGet(() -> userRepository.save(
                        new User(auth0Id, name, givenName, familyName, email)));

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

        posts = postRepository.getPublicFeedPosts(friends);
        model.addAttribute("posts", posts);
        model.addAttribute("post", new Post());
        return "posts/index";


    }

}
