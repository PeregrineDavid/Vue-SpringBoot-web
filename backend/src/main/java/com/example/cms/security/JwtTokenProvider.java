package com.example.cms.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * JWT 签发与校验（手册 §5：JJWT 0.13；§7.1：有效期 30-60 分钟，最长 2 小时）。
 * 密钥只从环境变量读取，不落仓库。
 */
@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final Duration ttl;

    public JwtTokenProvider(
            @Value("${CMS_JWT_SECRET:}") String secret,
            @Value("${cms.security.jwt.ttl-minutes:60}") long ttlMinutes) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "JWT 密钥缺失或过短：请设置环境变量 CMS_JWT_SECRET（HS256 至少 32 字节）");
        }
        if (ttlMinutes <= 0 || ttlMinutes > 120) {
            throw new IllegalStateException("cms.security.jwt.ttl-minutes 必须在 1-120 之间（手册要求不超过 2 小时）");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.ttl = Duration.ofMinutes(ttlMinutes);
    }

    public String createToken(AuthUser user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.username())
                .claim("uid", user.id())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(key)
                .compact();
    }

    /**
     * 校验签名与有效期，返回用户名；无效返回 null（调用方按未认证处理）。
     */
    public String parseUsername(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.getSubject();
        } catch (JwtException | IllegalArgumentException ex) {
            return null;
        }
    }

    public long ttlSeconds() {
        return ttl.toSeconds();
    }
}
