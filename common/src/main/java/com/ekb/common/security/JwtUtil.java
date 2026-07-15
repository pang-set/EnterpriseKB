package com.ekb.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类(网关 + auth-service 共用)
 */
public class JwtUtil {

    /** 默认密钥(生产环境应从配置读取) */
    private static final String DEFAULT_SECRET = "EnterpriseKB2026SecretKeyForJwtSigningMustBeLongEnough1234";
    /** 过期时间(毫秒): 12 小时 */
    private static final long EXPIRATION = 12 * 60 * 60 * 1000L;

    private final SecretKey key;
    private final long expiration;

    public JwtUtil() {
        this(DEFAULT_SECRET, EXPIRATION);
    }

    public JwtUtil(String secret, long expiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    public String generate(Long userId, String username, String realName, Long deptId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("realName", realName);
        if (deptId != null) {
            claims.put("deptId", deptId);
        }
        Date now = new Date();
        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiration))
                .signWith(key)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean verify(String token) {
        try {
            parse(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public UserContext toUserContext(String token) {
        Claims claims = parse(token);
        return UserContext.builder()
                .userId(claims.get("userId", Long.class))
                .username(claims.get("username", String.class))
                .realName(claims.get("realName", String.class))
                .deptId(claims.get("deptId", Long.class))
                .build();
    }

    public long getExpiration() {
        return expiration;
    }
}
