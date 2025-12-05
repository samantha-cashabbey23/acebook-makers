package com.makersacademy.acebook.config;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.github.javafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final Faker faker = new Faker();

    public DatabaseSeeder(UserRepository userRepository, PostRepository postRepository) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        seedUsersAndPosts();
    }

    private void seedUsersAndPosts() {
        // Optional cleanup
        postRepository.deleteAll();
        userRepository.deleteAll();

        // ---- Create Users ----
        List<User> users = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            String givenName = faker.name().firstName();
            String familyName = faker.name().lastName();
            String name = givenName + " " + familyName;
            String email = faker.internet().emailAddress();
            String auth0Id = "auth0|" + faker.internet().uuid();

            users.add(new User(auth0Id, name, givenName, familyName, email));
        }

        // Save users in one batch
        userRepository.saveAll(users);


        // ---- Create Posts ----
        List<Post> posts = new ArrayList<>();

        for (int i = 0; i < 20; i++) {
            Post post = new Post();

            post.setTitle(faker.lorem().sentence(2, 4));
            post.setContent(String.join("\n\n",
                    faker.lorem().paragraphs(faker.number().numberBetween(4, 7))
            ));

            // Assign random author
            post.setAuthor(users.get(faker.number().numberBetween(0, users.size())));

            // Random image URL
            String randomImageUrl = "https://picsum.photos/seed/" +
                    faker.number().randomNumber() + "/600/400";

            post.setImageUrl(faker.bool().bool()
                    ? randomImageUrl
                    : "https://picsum.photos/seed/default/600/400");

            // Random visibility (0=Private, 1=Friends, 2=Public)
            post.setVisibility(faker.number().numberBetween(0, 3));

            posts.add(post);
        }

        // Save posts in one batch
        postRepository.saveAll(posts);

        System.out.println("Database seeding complete!");
    }
}
