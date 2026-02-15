package com.todo.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT工具类
 */
@Component
public class JwtUtil {
    
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expiration}")
    private Long expiration;
    
    /** 短期有效期：1天 */
    private static final long SHORT_EXPIRATION = 24 * 60 * 60 * 1000L;
    
    /** 长期有效期：7天 */
    private static final long LONG_EXPIRATION = 7 * 24 * 60 * 60 * 1000L;
    
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    /**
     * 生成Token（默认使用配置的过期时间）
     */
    public String generateToken(String userId, String username) {
        return generateToken(userId, username, false);
    }
    
    /**
     * 生成Token
     * @param rememberMe 是否记住登录，true则7天有效，false则1天有效
     */
    public String generateToken(String userId, String username, boolean rememberMe) {
        Date now = new Date();
        long exp = rememberMe ? LONG_EXPIRATION : SHORT_EXPIRATION;
        Date expiryDate = new Date(now.getTime() + exp);
        
        return Jwts.builder()
                .subject(userId)
                .claim("username", username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }
    
    public String getUserIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getSubject();
    }
    
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
