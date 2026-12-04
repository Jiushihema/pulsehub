package com.example.demo.service;

import com.example.demo.common.Result;
import com.example.demo.dto.CreateUserRequest;
import com.example.demo.model.User;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;


@Service
public  class UserService {

    private final Map<Long,User> db =new ConcurrentHashMap<>();
    private final AtomicLong idGenerateor =new AtomicLong(1);
    public User createUser(CreateUserRequest createUserRequest) throws IllegalAccessException {
        for(User u:db.values()){
            if(Objects.equals(createUserRequest.getUsername(),u.getUsername())){
                throw new IllegalArgumentException("用户已存在");
            }
        }
        Long id=idGenerateor.getAndIncrement();
        User newUser=new User(id,createUserRequest.getUsername(),createUserRequest.getEmail());
        db.put(id,newUser);
        return newUser;
    }
    public User getUserByid(Long userId) throws IllegalAccessException {
        if(!db.containsKey(userId)){
            throw new IllegalArgumentException("用户不存在");
        }
        return db.get(userId);
    }
}

