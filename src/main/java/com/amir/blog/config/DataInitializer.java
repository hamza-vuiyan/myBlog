package com.amir.blog.config;

import com.amir.blog.model.Post;
import com.amir.blog.model.User;
import com.amir.blog.repository.PostRepository;
import com.amir.blog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    @Override
    public void run(String... args) throws Exception {
        // Initialize sample users if database is empty
        if (userRepository.count() == 0) {
            User admin = new User("admin", "password");
            User john = new User("john", "password");
            User jane = new User("jane", "password");

            userRepository.save(admin);
            userRepository.save(john);
            userRepository.save(jane);

            // Create sample posts
            Post post1 = new Post("Welcome to My Blog",
                "This is my first blog post. Welcome to my personal blogging website!", admin);
            Post post2 = new Post("Spring Boot is Amazing",
                "I've been learning Spring Boot and it's incredible how easy it makes web development.", admin);
            Post post3 = new Post("Hello World",
                "Just saying hello to the world from my new blog!", john);
            Post post4 = new Post("Learning Java",
                "Java is a powerful programming language that I'm enjoying learning.", john);
            Post post5 = new Post("Web Development Tips",
                "Here are some tips for aspiring web developers...", jane);

            postRepository.save(post1);
            postRepository.save(post2);
            postRepository.save(post3);
            postRepository.save(post4);
            postRepository.save(post5);

            System.out.println("Sample data initialized!");
        }
    }
}
