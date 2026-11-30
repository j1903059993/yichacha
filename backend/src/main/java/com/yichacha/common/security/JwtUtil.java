package com.yichacha.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Component
public class JwtUtil {

    private final SecretKey secretKey;
    private final long expireHours;

    public JwtUtil(
            @Value("${yichacha.jwt.secret}") String secret,
            @Value("${yichacha.jwt.expire-hours:168}") long expireHours) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireHours = expireHours;
    }

    public String generateToken(LoginUser user) {
        Instant now = Instant.now();
        var builder = Jwts.builder()
                .subject(String.valueOf(user.getUserId()))
                .claim("username", user.getUsername())
                .claim("nickname", user.getNickname())
                .claim("role", user.getRole())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(expireHours, ChronoUnit.HOURS)));
        if (user.getMerchantId() != null) {
            builder.claim("merchantId", user.getMerchantId());
        }
        return builder.signWith(secretKey).compact();
    }

    public LoginUser parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        Long userId = Long.valueOf(claims.getSubject());
        Number merchantIdNum = claims.get("merchantId", Number.class);
        Long merchantId = merchantIdNum != null ? merchantIdNum.longValue() : null;
        return LoginUser.builder()
                .userId(userId)
                .merchantId(merchantId)
                .username(claims.get("username", String.class))
                .nickname(claims.get("nickname", String.class))
                .role(claims.get("role", String.class))
                .build();
    }
}
