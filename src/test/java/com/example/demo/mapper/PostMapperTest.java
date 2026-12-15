package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.model.Comment;
import com.example.demo.model.Post;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.testng.asserts.Assertion;

@SpringBootTest
@Transactional
public class PostMapperTest {
    @Autowired
    private PostMapper postMapper;

    @Autowired
    private CommentMapper commentMapper;


    @Test
    public void delete(){
        Post post = new Post();
        post.setTitle("测试标题");
        post.setId(111L);
        post.setContent("测试内容");
        post.setUserId(111L);
        Comment comment = new Comment();

        comment.setUserId(111L);
        comment.setPostId(111L);
        comment.setId(111L);
        comment.setContent("测试评论");
        Long id=111L;
        postMapper.insert(post);
        commentMapper.insert(comment);
        LambdaQueryWrapper<Post> query =new LambdaQueryWrapper<>();
        query.eq(Post::getId,111L);

        LambdaQueryWrapper<Comment> commentquery = new LambdaQueryWrapper<>();

        commentquery.eq(Comment::getPostId,id);
        int delete = commentMapper.delete(commentquery);
        assert delete==1;

        postMapper.delete(query);
        assert commentMapper.selectCount(commentquery)==0;
    }

    @Test
    public void pagetest(){


        Page<Post> page = new Page<>(1,1);

        LambdaQueryWrapper<Post> query=new LambdaQueryWrapper<>();

        Post post = new Post();
        Post post1 = new Post();
        Post post2 = new Post();
        post.setTitle("1测试1");
        post1.setTitle("1测试2");
        post2.setTitle("1测试3");
        post.setStatus(1L);
        post1.setStatus(1L);
        post2.setStatus(0L);
        post1.setUserId(1L);
        post.setUserId(1L);
        post2.setUserId(1L);
        post.setContent("1");
        post1.setContent("1");
        post2.setContent("1");
        postMapper.insert(post);
        postMapper.insert(post1);
        postMapper.insert(post2);
        query.eq(Post::getStatus,1L)
                .like(Post::getTitle,"1");
        Page<Post> postPage = postMapper.selectPage(page, query);
        Assertions.assertEquals(2,postPage.getTotal());
        Assertions.assertEquals(1,postPage.getSize());
    }
}
