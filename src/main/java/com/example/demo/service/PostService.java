package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.Result;
import com.example.demo.dto.CreatePostRequest;
import com.example.demo.mapper.PostMapper;
import com.example.demo.model.Post;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService {
    @Autowired
    private PostMapper postMapper;



    public List<Post> searchPost(String keyword){
        LambdaQueryWrapper<Post> query=new LambdaQueryWrapper<>();
        query.eq(Post::getStatus,1L)
                .like(keyword!=null && !keyword.isEmpty(), Post::getTitle,keyword)
                .select(Post::getId,Post::getTitle)
                .orderByDesc(Post::getId);
        List<Post> posts = postMapper.selectList(query);
        return posts;
    }

    public Long countPostByUserIds(List<Long> userIds){
        LambdaQueryWrapper<Post> query=new LambdaQueryWrapper<>();
        query
                .ne(Post::getStatus,0L)
                .in(Post::getUserId,userIds);
        Long l = postMapper.selectCount(query);
        return l;
    }
    public Post createPost(CreatePostRequest createPostRequest){
        Post post = new Post();
        post.setContent(createPostRequest.getContent());
        post.setTitle(createPostRequest.getTitle());
        post.setUserId(createPostRequest.getUserId());

        post.setStatus(1L);
        int i = postMapper.insert(post);
        return post;
    }
}
