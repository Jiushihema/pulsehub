package com.example.demo.config;

import com.example.demo.common.JwtUtil;
import com.example.demo.common.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component // [固定模板] 交给 Spring 管理
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
        // 放行注册 POST /api/users（只放 POST，GET /api/users/{id} 照样拦）
        if ("POST".equalsIgnoreCase(req.getMethod()) && "/api/users".equals(req.getRequestURI())) {
            return true;
        }
        String auth = req.getHeader("Authorization"); // [活写法] 前端约定 Header 名
        if (auth == null || !auth.startsWith("Bearer ")) {
            resp.setStatus(401);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"code\":401,\"msg\":\"未登录或Token缺失\",\"data\":null}");
            return false;
        }
        try {
            Long userId = JwtUtil.parseUserId(auth.substring(7)); // 去掉 "Bearer "
            UserContext.setCurrentUser(userId);
            return true;
        } catch (Exception e) {
            resp.setStatus(401);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"code\":401,\"msg\":\"Token无效或已过期\",\"data\":null}");
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse resp, Object handler, Exception ex) {
        UserContext.clear(); // [铁律] 必须清理，防线程池串号！
    }
}