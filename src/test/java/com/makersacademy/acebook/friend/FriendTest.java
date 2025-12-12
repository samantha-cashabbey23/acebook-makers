package com.makersacademy.acebook.friend;

import com.makersacademy.acebook.model.Friend;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.FriendRepository;
import com.makersacademy.acebook.service.FriendshipService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/*
Some happy path unit tests below. Need to add tests for expected exceptions.
 */

@ExtendWith(MockitoExtension.class)
class FriendTest {
    @Mock
    private FriendRepository friendRepository;

    @InjectMocks
    private FriendshipService friendshipService;

    private User user1;
    private User user2;
    private User user3;

    @BeforeEach
    void setUp() {
        user1 = User.builder().id(1L).auth0Id("auth1").name("John Smith").givenName("John").familyName("Smith").email("jsmith@gmail.com").build();
        user2 = User.builder().id(2L).auth0Id("auth2").name("Anne Smith").givenName("Anne").familyName("Smith").email("asmith@gmail.com").build();
        user3 = User.builder().id(3L).auth0Id("auth3").name("First Last").givenName("First").familyName("Last").email("flast@gmail.com").build();
    }

    @Test
    void sendFriendRequest_verifyCorrectOrder() {
        // Friendships are saved with userA as the lower ID and userB as the higher ID.
        when(friendRepository.findByUserA_IdAndUserB_Id(1L, 2L)).thenReturn(Optional.empty());
        when(friendRepository.save(any(Friend.class))).thenAnswer(i -> i.getArguments()[0]);

        Friend result = friendshipService.sendFriendRequest(user1, user2);

        assertNotNull(result);
        assertEquals(user1, result.getUserA());
        assertEquals(user2, result.getUserB());
        assertEquals(0, result.getStatus());
        assertEquals(user1, result.getInitiator());
        verify(friendRepository).save(any(Friend.class));
    }

    @Test
    void acceptFriendRequest_updatesFriendshipStatus() {
        Friend friendship = Friend.builder().id(1L).userA(user1).userB(user2).status(0).initiator(user1).build();
        when(friendRepository.findByUserA_IdAndUserB_Id(1L, 2L)).thenReturn(Optional.of(friendship));
        when(friendRepository.save(any(Friend.class))).thenAnswer(i -> i.getArguments()[0]);

        Friend result = friendshipService.acceptFriendRequest(user1, user2);
        assertNotNull(result);
        assertEquals(1, result.getStatus());
        verify(friendRepository).save(friendship);
    }

    @Test
    void rejectFriendRequest_deletesFriendship() {
        Friend friendship = Friend.builder().id(1L).userA(user1).userB(user2).status(0).initiator(user1).build();
        when(friendRepository.findByUserA_IdAndUserB_Id(1L, 2L)).thenReturn(Optional.of(friendship));

        friendshipService.rejectFriendRequest(user1, user2);
        verify(friendRepository).delete(friendship);
    }

    @Test
    void RemoveFriendship() {
        Friend friendship = Friend.builder().id(1L).userA(user1).userB(user2).status(0).initiator(user1).build();
        when(friendRepository.findByUserA_IdAndUserB_Id(1L, 2L)).thenReturn(Optional.of(friendship));

        friendshipService.removeFriend(user1, user2);
        verify(friendRepository).delete(friendship);
    }
}
