package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.BizException;
import com.example.demo.common.ErrorCode;
import com.example.demo.common.UserContext;
import com.example.demo.dto.CreateCommentRequest;
import com.example.demo.dto.CreatePostRequest;
import com.example.demo.mapper.CommentMapper;
import com.example.demo.mapper.PostMapper;
import com.example.demo.model.Comment;
import com.example.demo.model.Post;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.util.List;

@Service
public class CommentService {
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private PostMapper postMapper;


    public Comment makeComment(CreateCommentRequest createCommentRequest){
        Post post = postMapper.selectById(createCommentRequest.getPostId());
        if(post==null){
            throw new BizException(ErrorCode.NOT_FOUND,"不存在该帖子");
        }
        Comment comment1 = new Comment();
        comment1.setPostId(post.getId());
        comment1.setUserId(UserContext.getCurrentUser());
        comment1.setContent(HtmlUtils.htmlEscape(createCommentRequest.getComment()));
        commentMapper.insert(comment1);
        return comment1;
    }

    public List<Comment> getCommentById(Long postId) {

        Post post = postMapper.selectById(postId);
        if(post==null){
            throw new BizException(ErrorCode.NOT_FOUND,"不存在该帖子");
        }

        LambdaQueryWrapper<Comment> query=new LambdaQueryWrapper<>();
        query.orderByAsc(Comment::getId)
                .eq(Comment::getPostId,postId);
        List<Comment> comments = commentMapper.selectList(query);

        return comments;
    }
}
