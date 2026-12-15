package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateUserRequest {
    @NotBlank(message = "用户名不可为空")
    private String username;
    @Email(message = "邮箱格式不正确")
    private String email;
    @NotBlank
    private String password;

}
