package com.soonmachine.movierating.modules.movie.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private final JwtProperties jwtProperties;
    private Key signingKey;

    public JwtUtil(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.signingKey = buildKey(jwtProperties.getSecret());
    }

    private Key buildKey(String secret) {
        if (secret == null || secret.isEmpty()) {
            secret = "ChangeThisSecretToAStrongRandomValue";
        }
        byte[] keyBytes;
        try {
            // 如果配置的是 Base64，优先直接解码使用
            keyBytes = Decoders.BASE64.decode(secret);
        } catch (IllegalArgumentException ex) {
            // 否则使用 SHA-256 对明文进行摘要，得到 256-bit 密钥
            keyBytes = sha256(secret.getBytes(StandardCharsets.UTF_8));
        }
        // 兜底：即使 Base64 解码得到的长度不足 32 字节，继续对原始 secret 进行 SHA-256
        if (keyBytes == null || keyBytes.length < 32) {
            keyBytes = sha256(secret.getBytes(StandardCharsets.UTF_8));
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private byte[] sha256(byte[] input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return md.digest(input);
        } catch (NoSuchAlgorithmException e) {
            // 理论上不会发生
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public String generateToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", userId);
        claims.put("uname", username);

        long now = System.currentTimeMillis();
        Integer expirationMinutes = jwtProperties.getExpirationMinutes();
        if (expirationMinutes == null) {
            expirationMinutes = 120; // 默认2小时
        }
        long expMillis = now + expirationMinutes * 60_000L;

        String issuer = jwtProperties.getIssuer();
        if (issuer == null) {
            issuer = "MovieRating";
        }
        
        return Jwts.builder()
                .setClaims(claims)
                .setIssuer(issuer)
                .setSubject(String.valueOf(userId))
                .setId(java.util.UUID.randomUUID().toString())
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(expMillis))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String getJti(String token) {
        return parseToken(token).getId();
    }
}


