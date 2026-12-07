package com.example.demo.practice.retest1;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 活动报名请求 DTO。
 * <p>
 * TODO 1：按以下业务规则补全字段上的 Jakarta 参数校验注解：
 * 1. nickname：必填且去除首尾空格后不能为空；
 * 2. contactEmail：必填且必须是合法邮箱格式（注意：仅保留 @Email 会放行 null）；
 * 3. seats：必填，且报名座位数至少为 1。
 */
@Data
public class SignupRequest {
    @NotBlank
    private String nickname;
    @NotNull
    @Email(message = "联系邮箱格式不正确")
    private String contactEmail;
    @NotNull
    @Min(1)
    private Integer seats;
}
