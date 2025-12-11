package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Friend;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.FriendRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.FriendshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class FriendsController {
    @Autowired
    private FriendRepository friendRepository;

    @Autowired
    private FriendshipService friendshipService;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/friends/{userId}")
    @ResponseBody
    public Iterable<Friend> getFriends(@PathVariable Long userId) {
        return friendRepository.findAllFriendsByUserId(userId);
    }

    @PostMapping("/friends/send-request")
    public Object sendFriendRequest(
       @AuthenticationPrincipal OAuth2User principal,
       @RequestParam Long recipientId) {
        String requesterAuth0Id = principal.getAttribute("sub");
        User requester = userRepository.findUserByAuth0Id(requesterAuth0Id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new IllegalArgumentException("Recipient not found"));

        friendshipService.sendFriendRequest(requester, recipient);
        return "redirect:/profile/" + recipientId;
    }


    @PostMapping("/friends/accept-request")
    @ResponseBody
    public Friend acceptFriendRequest(@RequestParam Long requesterId, @AuthenticationPrincipal OAuth2User principal) {
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new IllegalArgumentException("Requester not found"));

        String recipientAuth0Id = principal.getAttribute("sub");
        User recipient = userRepository.findUserByAuth0Id(recipientAuth0Id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return friendshipService.acceptFriendRequest(requester, recipient);
    }

    @GetMapping("/friends/pending-received-requests")
    @ResponseBody
    public Iterable<Friend> getPendingReceivedRequests(@AuthenticationPrincipal OAuth2User principal) {
        String recipientAuth0Id = principal.getAttribute("sub");
        User recipient = userRepository.findUserByAuth0Id(recipientAuth0Id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return friendRepository.findPendingReceivedRequests(recipient.getId());
    }

    @GetMapping("/friends/pending-sent-requests")
    @ResponseBody
    public Iterable<Friend> getSentRequests(@AuthenticationPrincipal OAuth2User principal) {
        String userAuth0Id = principal.getAttribute("sub");
        User user = userRepository.findUserByAuth0Id(userAuth0Id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return friendRepository.findPendingSentRequests(user.getId());
    }

    @PostMapping("/friends/reject-request")
    @ResponseBody
    public void rejectFriendRequest(@AuthenticationPrincipal OAuth2User principal, @RequestParam Long requesterId) {
        String recipientAuth0Id = principal.getAttribute("sub");
        User recipient = userRepository.findUserByAuth0Id(recipientAuth0Id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        User requester = userRepository.findById(requesterId)
                        .orElseThrow(() -> new IllegalArgumentException("Requester not found"));
        friendshipService.rejectFriendRequest(requester, recipient);
    }

    @PostMapping("/friends/remove-friend")
    @ResponseBody
    public void removeFriend(@AuthenticationPrincipal OAuth2User principal, @RequestParam Long userId) {
        String currentUserAuth0Id = principal.getAttribute("sub");
        User currentUser = userRepository.findUserByAuth0Id(currentUserAuth0Id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        User friendOfUser = userRepository.findById(userId)
                        .orElseThrow(() -> new IllegalArgumentException("User not found"));
        friendshipService.removeFriend(currentUser, friendOfUser);
    }
}
