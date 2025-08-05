package com.amir.blog.controller;

import com.amir.blog.model.Post;
import com.amir.blog.model.User;
import com.amir.blog.repository.PostRepository;
import com.amir.blog.repository.UserRepository;
import com.amir.blog.service.BlogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Collections;

@Controller
public class BlogController {

    @Autowired
    private BlogService blogService;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/")
    public String home(Model model, Principal principal) {
        try {
            model.addAttribute("posts", blogService.getAllPosts());
            model.addAttribute("currentUser", principal != null ? principal.getName() : null);
            model.addAttribute("activeUsers", userRepository.findByActiveTrue());
        } catch (Exception e) {
            model.addAttribute("posts", Collections.emptyList());
            model.addAttribute("activeUsers", Collections.emptyList());
            model.addAttribute("currentUser", principal != null ? principal.getName() : null);
        }
        return "home";
    }

    @GetMapping("/create-post")
    public String createPostForm(Model model) {
        try {
            model.addAttribute("activeUsers", userRepository.findByActiveTrue());
        } catch (Exception e) {
            model.addAttribute("activeUsers", Collections.emptyList());
        }
        return "create-post";
    }

    @PostMapping("/create-post")
    public String createPost(@RequestParam String title,
                             @RequestParam String content,
                             Principal principal) {
        try {
            User author = userRepository.findByUsername(principal.getName()).orElse(null);
            if (author != null) {
                Post newPost = new Post(title, content, author);
                postRepository.save(newPost);
            }
        } catch (Exception e) {
            // Handle error - could add flash message here
            System.err.println("Error creating post: " + e.getMessage());
        }
        return "redirect:/";
    }

    @GetMapping("/my-posts")
    public String myPosts(Model model, Principal principal) {
        try {
            User user = userRepository.findByUsername(principal.getName()).orElse(null);
            if (user != null) {
                model.addAttribute("posts", blogService.getPostsByUser(user));
            } else {
                model.addAttribute("posts", Collections.emptyList());
            }
            model.addAttribute("pageTitle", "My Posts");
            model.addAttribute("activeUsers", userRepository.findByActiveTrue());
        } catch (Exception e) {
            model.addAttribute("posts", Collections.emptyList());
            model.addAttribute("activeUsers", Collections.emptyList());
            model.addAttribute("pageTitle", "My Posts");
        }
        return "posts";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                              @RequestParam String password,
                              @RequestParam String confirmPassword,
                              RedirectAttributes redirectAttributes) {
        try {
            // Validate passwords match
            if (!password.equals(confirmPassword)) {
                redirectAttributes.addFlashAttribute("error", "Passwords do not match!");
                return "redirect:/register";
            }

            // Check if username already exists
            if (userRepository.findByUsername(username).isPresent()) {
                redirectAttributes.addFlashAttribute("error", "Username already exists!");
                return "redirect:/register";
            }

            // Create new user
            User newUser = new User(username, passwordEncoder.encode(password));
            userRepository.save(newUser);

            redirectAttributes.addFlashAttribute("success", "Account created successfully! You can now login.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Registration failed: " + e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/all-posts")
    public String allPosts(Model model) {
        try {
            model.addAttribute("posts", blogService.getAllPosts());
            model.addAttribute("activeUsers", userRepository.findByActiveTrue());
        } catch (Exception e) {
            model.addAttribute("posts", Collections.emptyList());
            model.addAttribute("activeUsers", Collections.emptyList());
        }
        return "all-posts";
    }

    @GetMapping("/user/{username}/posts")
    public String userPosts(@PathVariable String username, Model model) {
        try {
            User user = userRepository.findByUsername(username).orElse(null);
            if (user != null) {
                model.addAttribute("posts", blogService.getPostsByUser(user));
                model.addAttribute("pageTitle", "Posts by " + username);
                model.addAttribute("author", username);
            } else {
                model.addAttribute("posts", Collections.emptyList());
                model.addAttribute("pageTitle", "User not found");
                model.addAttribute("error", "User '" + username + "' not found");
            }
            model.addAttribute("activeUsers", userRepository.findByActiveTrue());
        } catch (Exception e) {
            model.addAttribute("posts", Collections.emptyList());
            model.addAttribute("activeUsers", Collections.emptyList());
            model.addAttribute("pageTitle", "Error");
            model.addAttribute("error", "Error loading posts: " + e.getMessage());
        }
        return "posts";
    }
}
