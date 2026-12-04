package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.CreateUserRequest;
import com.example.demo.model.User;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;


    public UserController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping
    public Result<User> createUser(@Valid @RequestBody CreateUserRequest req) throws IllegalAccessException {
        User user=userService.createUser(req);
        return Result.success(user);
    }

    @GetMapping("/{id}")
    public Result<User> getUser(@PathVariable long id) throws IllegalAccessException {
        return Result.success(userService.getUserByid(id));
    }

}
