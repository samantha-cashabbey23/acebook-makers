package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Objects;
//RestController
@Controller
public class UsersController {
    @Autowired
    UserRepository userRepository;

    @GetMapping("/users/after-login")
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
        if (givenName == null || familyName == null) {
            return new RedirectView("/complete-sign-up");
        }
        userRepository
                .findUserByAuth0Id(auth0Id)
                .orElseGet(() -> userRepository.save(new User(auth0Id, name, givenName, familyName, email)));

        return new RedirectView("/feed");
    }

    @GetMapping("/complete-sign-up")
    public String showCompleteSignUp() {
        return "auth/complete-sign-up";
    }

    @PostMapping("/complete-sign-up")
    public RedirectView completeSignUp(@RequestParam String givenName, @RequestParam String familyName) {
        DefaultOidcUser principal = (DefaultOidcUser) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String auth0Id = principal.getSubject();
        String email = principal.getEmail();
        String name = givenName + " " + familyName;

        userRepository
                .findUserByAuth0Id(auth0Id)
                .orElseGet(() -> userRepository.save(new User(auth0Id, name, givenName, familyName, email)));

        return new RedirectView("/feed");
   }
}