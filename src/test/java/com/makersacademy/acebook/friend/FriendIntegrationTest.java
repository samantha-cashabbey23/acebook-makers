package com.makersacademy.acebook.friend;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Map;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Import(TestSecurityConfiguration.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FriendIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    private User user1;
    private User user2;
    private OAuth2User oAuth2User1;
    private OAuth2User oAuth2User2;

    @BeforeEach
    void setUp() {
        user1 = userRepository.save(User.builder()
                .auth0Id("auth0|user1")
                .name("User One")
                .givenName("User")
                .familyName("One")
                .email("user1@gmail.com")
                .build());

        user2 = userRepository.save(User.builder()
                .auth0Id("auth0|user2")
                .name("User Two")
                .givenName("User")
                .familyName("Two")
                .email("user2@gmail.com")
                .build());

        oAuth2User1 = createTestUser("auth0|user1", "User One");
        oAuth2User2 = createTestUser("auth0|user2", "User Two");
    }

    private OAuth2User createTestUser(String auth0Id, String name) {
        Map<String, Object> attributes = Map.of(
                "sub", auth0Id,
                "name", name,
                "email", name.toLowerCase().replace(" ", "") + "@gmail.com"
        );

        return new DefaultOAuth2User(
                AuthorityUtils.createAuthorityList("ROLE_USER"),
                attributes,
                "sub"
        );
    }

    @Test
    void testGetEmptyFriendsList() throws Exception {
        mockMvc.perform(get("/friends/" + user1.getId()))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void testUserCanSendFriendRequest_shouldSeePendingRequest() throws Exception {
        mockMvc.perform(post("/friends/send-request")
                        .with(oauth2Login().oauth2User(oAuth2User1))
                        .param("recipientId", user2.getId().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/friends/pending-received-requests")
                .with(oauth2Login().oauth2User(oAuth2User2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value(0))
                .andExpect(jsonPath("$[0].userA.auth0Id").value("auth0|user1"))
                .andExpect(jsonPath("$[0].userB.auth0Id").value("auth0|user2"))
                .andExpect(jsonPath("$[0].initiator.id").value(user1.getId()))
                .andExpect(jsonPath("$[0].createdAt").exists())
                .andExpect(jsonPath("$[0].updatedAt").exists());

        mockMvc.perform(get("/friends/pending-sent-requests")
                .with(oauth2Login().oauth2User(oAuth2User1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value(0))
                .andExpect(jsonPath("$[0].userA.auth0Id").value("auth0|user1"))
                .andExpect(jsonPath("$[0].userB.auth0Id").value("auth0|user2"))
                .andExpect(jsonPath("$[0].initiator.id").value(user1.getId()))
                .andExpect(jsonPath("$[0].createdAt").exists())
                .andExpect(jsonPath("$[0].updatedAt").exists());
    }

    @Test
    void testAcceptFriendRequest_shouldAppearInFriendsList() throws Exception {
        mockMvc.perform(post("/friends/send-request")
                        .with(oauth2Login().oauth2User(oAuth2User1))
                        .param("recipientId", user2.getId().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/friends/accept-request")
                        .with(oauth2Login().oauth2User(oAuth2User2))
                        .param("requesterId", user1.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(1));

        mockMvc.perform(get("/friends/" + user1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value(1));

        mockMvc.perform(get("/friends/" + user2.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value(1));
    }

    @Test
    void testRejectFriendRequest_shouldNotAppearInFriendsList() throws Exception {
        mockMvc.perform(post("/friends/send-request")
                        .with(oauth2Login().oauth2User(oAuth2User1))
                        .param("recipientId", user2.getId().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/friends/reject-request")
                .with(oauth2Login().oauth2User(oAuth2User2))
                .param("requesterId", user1.getId().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/friends/" + user1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/friends/" + user2.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/friends/pending-received-requests")
                .with(oauth2Login().oauth2User(oAuth2User2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/friends/pending-sent-requests")
                        .with(oauth2Login().oauth2User(oAuth2User1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testRemoveFriend_shouldNotAppearInFriendsList() throws Exception {
        mockMvc.perform(post("/friends/send-request")
                        .with(oauth2Login().oauth2User(oAuth2User1))
                        .param("recipientId", user2.getId().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/friends/accept-request")
                        .with(oauth2Login().oauth2User(oAuth2User2))
                        .param("requesterId", user1.getId().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/friends/" + user1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/friends/" + user2.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(post("/friends/remove-friend")
                .with(oauth2Login().oauth2User(oAuth2User2))
                .param("userId", user1.getId().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/friends/" + user1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}