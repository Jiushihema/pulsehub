package com.example.demo.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class JwtUtil {

    // [按业务改/活写法] 密钥（HS256 要求至少 32 个字符，生产环境应放进环境变量/配置文件）
    private static final String SECRET = "pulsehub-secret-key-at-least-32-bytes-long";
    // [按业务改/活写法] 过期时间：这里设为 24 小时（单位：毫秒）
    private static final long EXPIRE_MS = 24 * 60 * 60 * 1000L;

    // [固定模板/死写法] 把字符串密钥转成 HMAC-SHA256 加密 Key
    private static final SecretKey KEY =
            Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    /**
     * 签发 Token（登录成功时调用）
     */
    public static String generateToken(Long userId) {
        Date now = new Date();
        Date expireAt = new Date(now.getTime() + EXPIRE_MS);

        return Jwts.builder()
                .subject(String.valueOf(userId)) // [按业务改] 把谁的门票写进 subject（这里只放 userId）
                .issuedAt(now)                   // [固定模板] 签发时间
                .expiration(expireAt)            // [固定模板] 过期时间
                .signWith(KEY)                   // [固定模板] 用私钥盖防伪章
                .compact();
    }

    /**
     * 解析并验签 Token（拦截器里调用；过期或被篡改会直接抛异常）
     */
    public static Long parseUserId(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(KEY)                 // [固定模板] 用同一把钥匙验防伪章
                .build()
                .parseSignedClaims(token)        // [固定模板] 验签并解析（失败直接抛 JwtException）
                .getPayload();                   // [固定模板] 取出载荷

        return Long.valueOf(claims.getSubject());
    }
}