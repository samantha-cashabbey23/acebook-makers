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

        // Extract Auth0 ID from OIDC token (this is the "sub" claim)
        String auth0Id = principal.getClaim("sub");


        // Look up or create the user
        userRepository
                .findByAuth0Id(auth0Id)
                .orElseGet(() -> userRepository.save(new User(auth0Id)));
        String auth0Id = principal.getSubject();
        String name = principal.getAttributes().get("name").toString();
        String email = principal.getEmail();
        String familyName = principal.getFamilyName();
        String givenName = principal.getGivenName();

        userRepository
                .findUserByAuth0Id(auth0Id)
                .orElseGet(() -> userRepository.save(new User(auth0Id, name, givenName, familyName, email)));

        return new RedirectView("/welcome");
    }
}
