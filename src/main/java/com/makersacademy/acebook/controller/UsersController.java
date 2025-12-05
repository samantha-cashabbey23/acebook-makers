package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

@RestController
public class UsersController {
    @Autowired
    UserRepository userRepository;

    @GetMapping("/loggedin")
    public RedirectView afterLogin() {
        DefaultOidcUser principal = (DefaultOidcUser) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        // Auth0 user identifier
        String auth0Id = principal.getSubject(); // use ONE version

        // Extract user details
        String name = principal.getAttributes().get("name").toString();
        String email = principal.getEmail();
        String familyName = principal.getFamilyName();
        String givenName = principal.getGivenName();

        // Look up user or create it
        userRepository
                .findUserByAuth0Id(auth0Id)
                .orElseGet(() -> userRepository.save(
                        new User(name, email, auth0Id, familyName, givenName)
                ));

        return new RedirectView("/welcome");
    }

}
