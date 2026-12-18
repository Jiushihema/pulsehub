package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.BizException;
import com.example.demo.common.ErrorCode;
import com.example.demo.common.JwtUtil;
import com.example.demo.common.Result;
import com.example.demo.dto.CreateUserRequest;
import com.example.demo.dto.LoginRequest;
import com.example.demo.mapper.UserMapper;
import com.example.demo.model.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;


@Service
public  class UserService {


    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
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
        BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
        String encode = bCryptPasswordEncoder.encode(createUserRequest.getPassword());
        newUser.setPasswordHash(encode);
        userMapper.insert(newUser);
        return newUser;
    }
    public User getUserByid(Long userId) throws IllegalAccessException {
        User user = userMapper.selectById(userId);
        if(user==null){
            throw new BizException(ErrorCode.BAD_REQUEST,"用户不存在，参数不合法");
        }
        return user;
    }

    public String login(LoginRequest loginRequest){
        LambdaQueryWrapper<User> query=new LambdaQueryWrapper<>();
        query.eq(User::getUsername,loginRequest.getUsername());
        User user = userMapper.selectOne(query);
        if(user==null){
            throw new BizException(ErrorCode.NOT_FOUND,"用户不存在");
        }
        String passwordHash = userMapper.selectById(user.getId()).getPasswordHash();
        if (!passwordEncoder.matches(loginRequest.getPassword(),passwordHash)) {
            throw new BizException(ErrorCode.BAD_REQUEST,"密码错误");
        }
        String s = JwtUtil.generateToken(user.getId());
        return s;

    }


}

