package com.makersacademy.acebook.profile;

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

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Import(TestSecurityConfiguration.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProfileIntegrationTest {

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
    void testViewOwnProfile_shouldSeeCreatePostForm() throws Exception {
        mockMvc.perform(get("/profile/" + user1.getId())
                        .with(oauth2Login().oauth2User(oAuth2User1)))
                .andExpect(status().isOk())
                .andExpect(view().name("profiles/profile"))
                .andExpect(model().attribute("user", hasProperty("auth0Id", is("auth0|user1"))))
                .andExpect(model().attribute("isCurrentUser", true))
                .andExpect(content().string(containsString("Create a Post")))
                .andExpect(content().string(containsString("name=\"title\"")))
                .andExpect(content().string(containsString("name=\"content\"")));
    }

    @Test
    void testViewAnotherUsersProfile_shouldNotSeeCreatePostForm() throws Exception {
        mockMvc.perform(get("/profile/" + user2.getId())
                        .with(oauth2Login().oauth2User(oAuth2User1)))
                .andExpect(status().isOk())
                .andExpect(view().name("profiles/profile"))
                .andExpect(model().attribute("user", hasProperty("auth0Id", is("auth0|user2"))))
                .andExpect(model().attribute("isCurrentUser", false))
                .andExpect(content().string(not(containsString("Create a Post"))))
                .andExpect(content().string(not(containsString("name=\"title\""))))
                .andExpect(content().string(not(containsString("name=\"content\""))));
    }

    @Test
    void testViewFriendsTab() throws Exception {
        mockMvc.perform(get("/profile/" + user2.getId())
                        .param("view", "friends")
                        .with(oauth2Login().oauth2User(oAuth2User1)))
                .andExpect(status().isOk())
                .andExpect(view().name("profiles/profile"))
                .andExpect(model().attribute("view", "friends"));
    }

    @Test
    void testViewPostsTab() throws Exception {
        mockMvc.perform(get("/profile/" + user2.getId())
                        .param("view", "posts")
                        .with(oauth2Login().oauth2User(oAuth2User1)))
                .andExpect(status().isOk())
                .andExpect(view().name("profiles/profile"))
                .andExpect(model().attribute("view", "posts"));
    }
}