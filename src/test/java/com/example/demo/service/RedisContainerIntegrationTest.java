package com.example.demo.service;

import com.example.demo.common.UserContext;
import com.example.demo.mapper.PostMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;


@SpringBootTest
@Testcontainers
public class RedisContainerIntegrationTest {

    @Container
    @ServiceConnection(name = "redis")
    static GenericContainer<?> redis=new GenericContainer<>("redis:7").withExposedPorts(6379);

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostService postService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    public void testRedis(){
        Assertions.assertFalse(stringRedisTemplate.hasKey("pulsehub:post:detail:"+1000121L));
        postService.getPostById(1000121L);
        Assertions.assertTrue(stringRedisTemplate.hasKey("pulsehub:post:detail:"+1000121L));


    }

    @Test
    public void tooglelike(){
        Assertions.assertFalse(stringRedisTemplate.hasKey("pulsehub:post:like"+1000121L));
        UserContext.setCurrentUser(1L);
        Assertions.assertFalse(stringRedisTemplate.opsForSet().isMember("pulsehub:post:like"+1000121L,String.valueOf(UserContext.getCurrentUser())));

        postService.toggleLike(1000121L,1L);
        Assertions.assertTrue(stringRedisTemplate.hasKey("pulsehub:post:like"+1000121L));
        Assertions.assertTrue(stringRedisTemplate.opsForSet().isMember("pulsehub:post:like"+1000121L,String.valueOf(UserContext.getCurrentUser())));
    }


}
