package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.model.Friend;
import com.makersacademy.acebook.repository.PostLikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.repository.FriendRepository;
import com.makersacademy.acebook.service.FriendshipService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class FeedController {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final FriendRepository friendRepository;
    private final FriendshipService friendshipService;
    private final PostLikeRepository postLikeRepository;

    public FeedController(PostRepository postRepository, UserRepository userRepository, FriendRepository friendsRepository, FriendshipService friendshipService, PostLikeRepository postLikeRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.friendRepository = friendsRepository;
        this.friendshipService = friendshipService;
        this.postLikeRepository = postLikeRepository;
    }

        //Displays public and friends' posts to the signed-in user
    @GetMapping("/feed")
    public String feed(Model model, @ModelAttribute Post post,
                               @AuthenticationPrincipal OAuth2User principal) {



        // not logged in
        if (principal == null) {
            List<Post> posts;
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

        List<User> friends = friendshipService.getFriendsForUser(user.getId());
        model.addAttribute("friends", friends);

        List<Post> posts = postRepository.getPublicFeedPosts(friends);
        model.addAttribute("posts", posts);

        // --- LIKE COUNTS (Batch) ---
        Map<Long, Long> rawLikeCounts = postLikeRepository.getLikeCountsMap();

        Map<Long, Integer> likeCountsMap = new HashMap<>();
        for (Post p : posts) {
            long count = rawLikeCounts.getOrDefault(p.getId(), 0L);
            likeCountsMap.put(p.getId(), (int) count);
        }
        model.addAttribute("likeCountsMap", likeCountsMap);

        // --- USER LIKED POSTS (Batch) ---
        List<Long> likedPostIds = postLikeRepository.findPostIdsLikedByUser(user);

        Map<Long, Boolean> userLikesMap = new HashMap<>();
        for (Post p : posts) {
            userLikesMap.put(p.getId(), likedPostIds.contains(p.getId()));
        }
        model.addAttribute("userLikesMap", userLikesMap);

        // Additional
        model.addAttribute("currentUser", user);
        model.addAttribute("post", new Post());

        return "posts/index";
    }

//        Map<Long, Long> rawLikeCounts = postLikeRepository.getLikeCountsMap();
//
//        Map<Long, Integer> likeCountsMap = new HashMap<>();
//        for (Post p : posts) {
//            long count = rawLikeCounts.getOrDefault(p.getId(), 0L);
//            likeCountsMap.put(p.getId(), (int) count);
//        }
//        model.addAttribute("likeCountsMap", likeCountsMap);
//
//
//
//        posts = postRepository.getPublicFeedPosts(friends);
//
//        Iterable<Post> liked_posts = postRepository.findAllWithLikes();
//
//        // Compute like counts for all posts with a single query
//        Map<Long, Long> likeCountsMapLong = postLikeRepository.getLikeCountsMap();
//        Map<Long, Integer> likeCountsMap = new HashMap<>();
//        for (Post liked_post : liked_posts) {
//            likeCountsMap.put(liked_post.getId(), likeCountsMapLong.getOrDefault(liked_post.getId(), 0L).intValue());
//        }
//        model.addAttribute("likeCountsMap", likeCountsMap);
//
//        Map<Long, Boolean> userLikesMap = new HashMap<>();
//        for (Post liked_post : liked_posts) {
////            boolean liked = false;
//             boolean liked = postLikeRepository.findByUserAndPost(user, liked_post).isPresent();
//            userLikesMap.put(liked_post.getId(), liked);
//        }
//        model.addAttribute("userLikesMap", userLikesMap);
//        model.addAttribute("currentUser", user); // for other uses
//
//
//
//        model.addAttribute("posts", posts);
////        model.addAttribute("post", new Post());
//        return "posts/index";
//
//
//    }

}
