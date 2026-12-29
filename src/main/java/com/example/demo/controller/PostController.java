package com.example.demo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.RateLimit;
import com.example.demo.common.Result;
import com.example.demo.common.UserContext;
import com.example.demo.dto.CreatePostRequest;
import com.example.demo.dto.UpdatePostRequest;
import com.example.demo.model.Post;
import com.example.demo.service.PostService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.naming.event.ObjectChangeListener;
import java.util.List;
import java.util.Map;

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

    @PutMapping("/{id}")
    public Result<Post> updatePostByid(@Valid @RequestBody UpdatePostRequest updatePostRequest,@PathVariable Long id){
        return Result.success(postService.updateByid(updatePostRequest,id));
    }

    @GetMapping("/{id}")
    @RateLimit(maxRequests = 3, windowSeconds = 10)
    public Result<Post> getPostByid(@PathVariable Long id){
        return Result.success(postService.getPostById(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteByid(@PathVariable Long id){
        postService.deleteByid(id);
        return Result.success(null);
    }

    @GetMapping
    public Result<Page<Post>> getPagePost(@RequestParam(defaultValue = "1") Long current,@RequestParam(defaultValue = "10") Long size,@RequestParam(required = false) String keyword){
        return Result.success(postService.getPagePost(current,size,keyword));
    }

    @GetMapping("/cursor")
    public Result<List<Post>> cursorPage(@RequestParam(required = false) Long lastId,@RequestParam(defaultValue = "10") Long size){
        return Result.success(postService.cursorPage(lastId,size)) ;
    }


    @PostMapping("/{id}/like")
    public Result<Long> toogleLike(@PathVariable Long id){
        return Result.success(postService.toggleLike(id, UserContext.getCurrentUser()));
    }


    @GetMapping("/hot")
    public Result<List<Map<String, Object>>> getHot(@RequestParam(defaultValue = "10") int tops){
        return Result.success(postService.getHot(tops));
    }
}







