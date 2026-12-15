package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.CreateUserRequest;
import com.example.demo.dto.LoginRequest;
import com.example.demo.model.User;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Slf4j
public class UserController {

    private final UserService userService;


    public UserController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping
    public Result<User> createUser(@Valid @RequestBody CreateUserRequest req) throws IllegalAccessException {
        User user=userService.createUser(req);
        log.info("用户创建成功: {}",user);
        return Result.success(user);
    }

    @GetMapping("/{id}")
    public Result<User> getUser(@PathVariable long id) throws IllegalAccessException {
        return Result.success(userService.getUserByid(id));
    }

    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody LoginRequest loginRequest){
        return Result.success(userService.login(loginRequest));
    }

}
