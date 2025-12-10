package com.makersacademy.acebook.controller;
import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;


@Controller
public class PostsController {

    @Autowired
    PostRepository repository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    CommentRepository commentRepository;

//
//    @GetMapping("/posts")
//    public String index(Model model) {
//        Iterable<Post> posts = repository.findAll();
//        model.addAttribute("posts", posts);
//        model.addAttribute("post", new Post());
//        return "posts/index";
//    }

//    @PostMapping("/posts")
//    public RedirectView create(@ModelAttribute Post post,
//                               @AuthenticationPrincipal OAuth2User principal) {
//        String auth0Id = principal.getAttribute("sub");
//        String name = principal.getAttribute("name");
//        String email = principal.getAttribute("email");
//        String givenName = principal.getAttribute("given_name");
//        String familyName = principal.getAttribute("family_name");
//
//        // Find or create the user
//        User user = userRepository.findUserByAuth0Id(auth0Id)
//                .orElseGet(() -> userRepository.save(
//                        new User(auth0Id, name, givenName, familyName, email)));
//
//        // Attach user to post
//        post.setAuthor(user);
//
//        Post savedPost = repository.save(post);
//        return new RedirectView("/posts/" + savedPost.getId());
//    }

    @GetMapping("/feed/{id}")
    public String show(@PathVariable Long id, Model model, @AuthenticationPrincipal OAuth2User principal) {
        String auth0Id = principal.getAttribute("sub");
        Post post = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid post Id:" + id));
        Iterable<Comment> comments = commentRepository.findAllByPostId(id);
        User currentUser = userRepository.findUserByAuth0Id(auth0Id)
                        .orElseThrow(() -> new IllegalArgumentException("User not found"));
        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        model.addAttribute("currentUser", currentUser);
        return "posts/show";
    }

    // Add comment via AJAX and return comment JSON
    @PostMapping("/feed/{id}/newComment")
    @ResponseBody
    public Comment submitComment(@PathVariable Long id, @RequestBody Comment comment, @AuthenticationPrincipal OAuth2User principal){
        String auth0Id = principal.getAttribute("sub");
        User user = userRepository.findUserByAuth0Id(auth0Id)
                        .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Post post = repository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Post not found"));
        comment.setPost(post);
        comment.setUser(user);

        return commentRepository.save(comment);
    }

}