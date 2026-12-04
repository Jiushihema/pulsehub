package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class CreateUserRequest {
    @NotBlank(message = "用户名不可为空")
    private String username;
    @Email(message = "邮箱格式不正确")
    private String email;

    public CreateUserRequest(String username, String email) {
        this.username = username;
        this.email = email;
    }
    public CreateUserRequest(){};

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
