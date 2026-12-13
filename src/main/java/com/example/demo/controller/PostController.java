package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.CreatePostRequest;
import com.example.demo.model.Post;
import com.example.demo.service.PostService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;
    @GetMapping("/getByKeyword")
    public Result<List<Post>> getPostsByKeyword(@RequestParam(name = "keyword",required = false) String keyword){
        return Result.success(postService.searchPost(keyword));
    }

    @PostMapping
    public Result<Post> createPost(@RequestBody @Valid CreatePostRequest createPostRequest){
        Post post = postService.createPost(createPostRequest);
        return Result.success(post);
    }
}
