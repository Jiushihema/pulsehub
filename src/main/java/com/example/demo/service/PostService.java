package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.BizException;
import com.example.demo.common.ErrorCode;
import com.example.demo.common.UserContext;
import com.example.demo.dto.CreatePostRequest;
import com.example.demo.dto.UpdatePostRequest;
import com.example.demo.mapper.CommentMapper;
import com.example.demo.mapper.PostMapper;
import com.example.demo.model.Comment;
import com.example.demo.model.Post;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PostService {
    @Autowired
    private PostMapper postMapper;
    @Autowired
    private CommentMapper commentMapper;


    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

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
        post.setContent(HtmlUtils.htmlEscape(createPostRequest.getContent()));
        post.setTitle(HtmlUtils.htmlEscape(createPostRequest.getTitle()));
        post.setUserId(UserContext.getCurrentUser());

        post.setStatus(1L);
        int i = postMapper.insert(post);

        return post;
    }

    public Post getPostById(Long id) {
        String key = "pulsehub:post:detail:" + id;
        int i = ThreadLocalRandom.current().nextInt(60);

        String s = stringRedisTemplate.opsForValue().get(key);

        if (s == null) {
            Post post = postMapper.selectById(id);
            if (post == null) {

                stringRedisTemplate.opsForValue().set(key, " ",Duration.ofSeconds(300L+i));
                throw new BizException(ErrorCode.NOT_FOUND, "帖子不存在");
            } else {

                stringRedisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(post),Duration.ofSeconds(300L+i));
                return post;
            }
        } else if (" ".equals(s)) {
            throw new BizException(ErrorCode.NOT_FOUND, "帖子不存在");
        }
        return objectMapper.readValue(s, Post.class);
    }
    public Post updateByid(UpdatePostRequest updatePostRequest,Long id){
        Post post1 = postMapper.selectById(id);
        if(post1==null){
            throw new BizException(ErrorCode.NOT_FOUND,"帖子不存在");
        }
        post1.setTitle(HtmlUtils.htmlEscape(updatePostRequest.getTitle()));
        post1.setContent(HtmlUtils.htmlEscape(updatePostRequest.getContent()));

        if (!post1.getUserId().equals(UserContext.getCurrentUser())) {
            throw new BizException(ErrorCode.FORBIDDEN,"权限不足");
        }
        postMapper.updateById(post1);
        stringRedisTemplate.delete("pulsehub:post:detail:" + id);
        return post1;
    }
    @Transactional
    public Void deleteByid(Long id) {
        LambdaQueryWrapper<Comment> query=new LambdaQueryWrapper<>();
        query.eq(Comment::getPostId,id);
        Post post = postMapper.selectOne(new LambdaQueryWrapper<Post>().eq(Post::getId, id));
        if(post==null){
            throw new BizException(ErrorCode.NOT_FOUND,"不存在该帖子");
        }
        if(!(post.getUserId().equals(UserContext.getCurrentUser()))){
            throw new BizException(ErrorCode.FORBIDDEN,"权限不足");
        }

        commentMapper.delete(query);
        int rows = postMapper.deleteById(id);
        stringRedisTemplate.delete("pulsehub:post:detail:" + id);
        if(rows==0){
            throw new BizException(ErrorCode.NOT_FOUND,"不存在该帖子");
        }
        return null;
    }

    public Page<Post> getPagePost(Long current, Long size, String keyword) {

        if(current<1 || size<1 || size>50){
            throw  new BizException(ErrorCode.BAD_REQUEST,"参数不合法");
        }
        LambdaQueryWrapper<Post> query=new LambdaQueryWrapper<>();

        Page<Post> page = new Page<>(current, size);
        query.eq(Post::getStatus,1L).like(keyword != null && !keyword.isBlank(),Post::getTitle,keyword)
                .select(Post::getId,Post::getUserId,Post::getTitle,Post::getStatus)
                .orderByDesc(Post::getId);
        return postMapper.selectPage(page, query);

    }


    public List<Post> cursorPage(Long lastId, Long size) {
        if(size<1 || size>50){
            throw new BizException(ErrorCode.BAD_REQUEST,"参数不合法");
        }
        Page<Post> page = new Page<>(1, size, false);
        LambdaQueryWrapper<Post> objectLambdaQueryWrapper = new LambdaQueryWrapper<>();

        objectLambdaQueryWrapper.lt(lastId!=null,Post::getId,lastId)
                .select(Post::getId,Post::getUserId,Post::getTitle,Post::getStatus)
                .orderByDesc(Post::getId);
        Page<Post> postPage = postMapper.selectPage(page, objectLambdaQueryWrapper);

        return postPage.getRecords();
    }



    public Long toggleLike(Long postId,Long userId){
        Post post = postMapper.selectById(postId);
        if(post==null){
            throw new BizException(ErrorCode.BAD_REQUEST,"帖子不存在");
        }
        String key="pulsehub:post:like"+postId;
        String member=String.valueOf(userId);
        String zkey="pulsehub:post:hot";

        Boolean member1 = stringRedisTemplate.opsForSet().isMember(key, member);
        if(Boolean.TRUE.equals(member1)){
            stringRedisTemplate.opsForSet().remove(key,member);
            stringRedisTemplate.opsForZSet().incrementScore(zkey,String.valueOf(postId),-1.0);
        }else{
            stringRedisTemplate.opsForSet().add(key,member);
            stringRedisTemplate.opsForZSet().incrementScore(zkey,String.valueOf(postId),1.0);
        }
        stringRedisTemplate.expire(zkey, Duration.ofHours(24));
        return stringRedisTemplate.opsForSet().size(key);
    }


    public List<Map<String,Object>> getHot(int top){
        if (top < 1 || top > 50) {
            throw new BizException(ErrorCode.BAD_REQUEST, "参数不合法");
        }
        Set<ZSetOperations.@NonNull TypedTuple<String>> typedTuples = stringRedisTemplate.opsForZSet().reverseRangeWithScores("pulsehub:post:hot", 0, top - 1);
        List<Map<String,Object>> ans = new ArrayList<>();
        for (ZSetOperations.TypedTuple<String> typedTuple : typedTuples) {
            HashMap<String,Object> objectObjectHashMap = new HashMap<>();
            objectObjectHashMap.put("postId",Long.valueOf(typedTuple.getValue()));
            objectObjectHashMap.put("score",typedTuple.getScore());
            ans.add(objectObjectHashMap);
        }
        return ans;
    }
}
