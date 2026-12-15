package com.example.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration // [固定模板] 声明这是一个 Spring 配置类
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)        // [固定模板] 把安检员挂上去
                .addPathPatterns("/api/**")             // [活写法] 拦截所有 /api/ 开头的接口
                .excludePathPatterns("/api/users/login"); // [活写法] 放行登录接口（注册 POST /api/users 已在 AuthInterceptor 里单独放行）
    }
}