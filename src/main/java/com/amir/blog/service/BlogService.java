package com.amir.blog.service;

import com.amir.blog.model.Post;
import com.amir.blog.model.User;
import com.amir.blog.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BlogService {
    @Autowired
    private PostRepository postRepository;


    public List<Post> getAllPosts() {
        return postRepository.findAllByOrderByCreatedDesc();
    }

    public List<Post> getPostsByUser(User user) {
        return postRepository.findByAuthorOrderByCreatedDesc(user);
    }

}
