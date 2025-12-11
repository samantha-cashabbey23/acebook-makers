package com.makersacademy.acebook.profile;

import com.makersacademy.acebook.controller.ProfileController;
import com.makersacademy.acebook.model.Friend;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.FriendRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.*;

public class ProfileControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private FriendRepository friendRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private Model model;

    @InjectMocks
    private ProfileController profileController;

    private User mainUser;
    private User friendUser;
    private Post post;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        mainUser = new User("auth0|111", "jdoe", "John", "Doe", "john@example.com");
        mainUser.setId(10L);
        mainUser.setAvatarUrl("avatar1.jpg");

        friendUser = new User("auth0|222", "jsmith", "Jane", "Smith", "jane@example.com");
        friendUser.setId(20L);
        friendUser.setAvatarUrl("avatar2.jpg");

        post = new Post("Hello", "This is a test post", "image.jpg");
        post.setAuthor(mainUser);
        post.setCreatedAt(LocalDateTime.now());
    }

//    @Test
//    public void returns404WhenUserNotFound() {
//        when(userRepository.findById(99L)).thenReturn(Optional.empty());
//
//        String result = profileController.getProfile(99L, model);
//
//        assertThat(result, equalTo("error/404"));
//    }

//    @Test
//    public void loadsUserFriendsAndPosts() {
//        when(userRepository.findById(10L)).thenReturn(Optional.of(mainUser));
//
//        Friend friendA = new Friend();
//        friendA.setUserA(mainUser);
//        friendA.setUserB(friendUser);
//        friendA.setStatus(1);
//
//        when(friendRepository.findByUserAAndStatus(mainUser, 1))
//                .thenReturn(List.of(friendA));
//        when(friendRepository.findByUserBAndStatus(mainUser, 1))
//                .thenReturn(List.of());
//
//        when(postRepository.findByAuthorOrderByCreatedAtDesc(mainUser))
//                .thenReturn(List.of(post));
//
//        String result = profileController.getProfile(10L, model);
//
//        assertThat(result, equalTo("profiles/profile"));
//
//        verify(model).addAttribute("user", mainUser);
//        verify(model).addAttribute(eq("friends"), ArgumentMatchers.anyList());
//        verify(model).addAttribute(eq("posts"), eq(List.of(post)));
//    }
//
//    @Test
//    public void combinesFriendsCorrectly() {
//        // Mock Repo Returns
//        when(userRepository.findById(1L)).thenReturn(Optional.of(mainUser));
//
//        Friend f1 = new Friend();
//        f1.setUserA(mainUser);
//        f1.setUserB(friendUser);
//        f1.setStatus(1);
//
//        when(friendRepository.findByUserAAndStatus(mainUser, 1))
//                .thenReturn(Collections.singletonList(f1));
//        when(friendRepository.findByUserBAndStatus(mainUser, 1))
//                .thenReturn(Collections.emptyList());
//
//        when(postRepository.findByAuthorOrderByCreatedAtDesc(mainUser))
//                .thenReturn(Collections.emptyList());
//
//        Model model = new ExtendedModelMap();
//        profileController.getProfile(1L, model);
//
//        List<User> friends = (List<User>) model.getAttribute("friends");
//
//        assertNotNull(friends);
//        assertEquals(1, friends.size());
//        assertEquals(friendUser, friends.get(0));
//    }
}
