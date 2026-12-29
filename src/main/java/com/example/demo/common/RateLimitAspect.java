package com.example.demo.common;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Slf4j
@Aspect                                                               // 【固定模板】声明这是一个 AOP 切面
@Component                                                            // 【固定模板】交给 Spring 管理
public class RateLimitAspect {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    // 拦截所有贴了 @RateLimit 的方法，并把注解对象自动传给参数 rateLimit
    @Around("@annotation(rateLimit)")                                 // 【固定模板】环绕通知
    public Object checkLimit(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        // 1. 拼限流 Key：方法名 + 当前用户（未登录则用 "anon" 兜底）
        String methodName = joinPoint.getSignature().toShortString();
        Long userId = UserContext.getCurrentUser();
        String key = "pulsehub:ratelimit:" + methodName + ":" + (userId != null ? userId : "anon");

        // 2. Redis 计数器 +1（固定窗口限流）
        Long count = stringRedisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            // 第一次进来，给这个窗口设过期时间
            stringRedisTemplate.expire(key, Duration.ofSeconds(rateLimit.windowSeconds()));
        }

        // 3. 超限直接拦下抛 429，不执行目标 Controller 方法！
        if (count != null && count > rateLimit.maxRequests()) {
            log.warn("触发限流 key={}, count={}/{}", key, count, rateLimit.maxRequests());
            throw new BizException(ErrorCode.TOO_MANY_REQUESTS, "请求过于频繁，请稍后再试");
        }

        // 4. 没超限：放行执行真正的 Controller 方法！
        return joinPoint.proceed();
    }
}