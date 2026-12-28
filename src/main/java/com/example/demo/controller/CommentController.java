package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.CreateCommentRequest;
import com.example.demo.model.Comment;
import com.example.demo.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class CommentController {
    @Autowired
    private CommentService commentService;


    @PostMapping("/{postId}/comments")
    public Result<Comment> createComments(@PathVariable("postId") Long postId, @Valid @RequestBody CreateCommentRequest createCommentRequest){
        createCommentRequest.setPostId(postId);
        return Result.success(commentService.makeComment(createCommentRequest));
    }
    @GetMapping("/{postId}/comments")
    public Result<List<Comment>> getCommentByid(@PathVariable("postId") Long postId){
        return Result.success(commentService.getCommentById(postId));
    }
}
