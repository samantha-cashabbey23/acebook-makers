package com.makersacademy.acebook.service;

import com.makersacademy.acebook.model.Friend;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.FriendRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/*
status:
0 pending
1 accepted

delete friendship if rejected or removed
 */

@Service
@RequiredArgsConstructor
public class FriendshipService {

    private final FriendRepository friendRepository;

    @Transactional
    public Friend sendFriendRequest(User requester, User recipient) {
        if (requester.getAuth0Id().equals(recipient.getAuth0Id())) {
            throw new IllegalArgumentException("Cannot send friend request to yourself");
        }

        Optional<Friend> existing = findFriendship(requester, recipient);
        if (existing.isPresent()) {
            throw new IllegalStateException("Friendship already exists");
        }

        User userA = requester.getId() < recipient.getId() ? requester : recipient;
        User userB = requester.getId() < recipient.getId() ? recipient : requester;

        return friendRepository.save(Friend.builder()
                .userA(userA)
                .userB(userB)
                .status(0)
                .initiator(requester)
                .build());
    }

    @Transactional
    public Friend acceptFriendRequest(User requester, User recipient) {
        Friend friendship = findFriendship(requester, recipient)
                .orElseThrow(() -> new IllegalArgumentException("No friendship exists"));

        if (friendship.getStatus() != 0) {
            throw new IllegalStateException("Friend request is not pending");
        }

        if (friendship.getInitiator().getAuth0Id().equals(recipient.getAuth0Id())) {
            throw new IllegalStateException("Cannot accept friend request from yourself");
        }

        friendship.setStatus(1);
        return friendRepository.save(friendship);
    }

    @Transactional
    public void rejectFriendRequest(User requester, User recipient) {
        Friend friendship = findFriendship(requester, recipient).orElseThrow(() -> new IllegalArgumentException("No friendship exists"));

        if (friendship.getInitiator().getAuth0Id().equals(recipient.getAuth0Id())) {
            throw new IllegalArgumentException("Cannot reject friend request to yourself");
        }

        if (friendship.getStatus() != 0) {
            throw new IllegalStateException("Friend request is not pending");
        }

        friendRepository.delete(friendship);
    }

    @Transactional
    public void removeFriend(User User1, User User2) {
        Friend friendship = findFriendship(User1, User2).orElseThrow(() -> new IllegalArgumentException("No friendship exists"));
        friendRepository.delete(friendship);
    }


    //    Ensures that userA has the smaller ID so that we don't duplicate friendships
    private Optional<Friend> findFriendship(User user1, User user2) {
        Long smallerId = Math.min(user1.getId(), user2.getId());
        Long largerId = Math.max(user1.getId(), user2.getId());

        return friendRepository.findByUserA_IdAndUserB_Id(smallerId, largerId);
    }

    public boolean areFriends(User user1, User user2) {
        return findFriendship(user1, user2)
                .map(f -> f.getStatus() == 1)
                .orElse(false);
    }

    public boolean isPending(User user1, User user2) {
        return findFriendship(user1, user2)
                .map(f -> f.getStatus() == 0)
                .orElse(false);
    }

    public List<User> getFriendsForUser(Long userId) {
        List<Friend> friendships = friendRepository.findAllFriendsByUserId(userId);

        return friendships.stream()
                .map(friendship -> {
                    if (friendship.getUserA().getId().equals(userId)) {
                        return friendship.getUserB();
                    } else {
                        return friendship.getUserA();
                    }
                })
                .collect(Collectors.toList());
    }
}
