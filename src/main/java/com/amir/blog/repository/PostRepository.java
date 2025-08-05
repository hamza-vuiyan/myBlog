package com.amir.blog.repository;

import com.amir.blog.model.Post;
import com.amir.blog.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByAuthorOrderByCreatedDesc(User author);
    List<Post> findAllByOrderByCreatedDesc();
}
