package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.Result;
import com.example.demo.dto.CreateUserRequest;
import com.example.demo.mapper.UserMapper;
import com.example.demo.model.User;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;


@Service
public  class UserService {


    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User createUser(CreateUserRequest createUserRequest) throws IllegalAccessException {
        LambdaQueryWrapper<User> query = new LambdaQueryWrapper<>();

        query.eq(User::getUsername,createUserRequest.getUsername());
        User existing = (User) userMapper.selectOne(query);
        if(existing!=null){
            throw new IllegalArgumentException("已存在用户");
        }
        User newUser = new User();
        newUser.setEmail(createUserRequest.getEmail());
        newUser.setUsername(createUserRequest.getUsername());
        userMapper.insert(newUser);
        return newUser;
    }
    public User getUserByid(Long userId) throws IllegalAccessException {
        User user = userMapper.selectById(userId);
        if(user==null){
            throw new IllegalArgumentException("用户不存在");
        }
        return user;
    }


}

