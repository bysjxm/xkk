package com.xiong.travel.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expire-time}")
    private long expireTime;

    /**
     * 生成用户Token
     */
    public String generateUserToken(String username, Long userId) {
        Key key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));

        // 设置自定义claims
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expireTime))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }


    /**
     * 获取Token剩余有效期（秒）
     */
    public long getRemainingExpireTime(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            Date expiration = claims.getExpiration();
            long currentTime = System.currentTimeMillis();
            long remainingMs = expiration.getTime() - currentTime;
            return remainingMs > 0 ? remainingMs / 1000 : 0;
        } catch (ExpiredJwtException e) {
            return 0;
        } catch (Exception e) {
            throw new RuntimeException("Token解析失败：" + e.getMessage());
        }
    }

    /**
     * 从Token中获取用户名
     */
    public String getUsernameFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }

    /**
     * 从Token中获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        return getClaimsFromToken(token).get("userId", Long.class);
    }

    /**
     * 验证Token有效性
     */
    public boolean validateToken(String token) {
        try {
            getClaimsFromToken(token);
            return true;
        } catch (ExpiredJwtException e) {
            throw new RuntimeException("Token已过期");
        } catch (MalformedJwtException e) {
            throw new RuntimeException("Token格式无效");
        } catch (SignatureException e) {
            throw new RuntimeException("Token签名已篡改");
        } catch (Exception e) {
            throw new RuntimeException("Token无效");
        }
    }

    /**
     * 从Token中获取Claims
     */
    private Claims getClaimsFromToken(String token) {
        Key key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}