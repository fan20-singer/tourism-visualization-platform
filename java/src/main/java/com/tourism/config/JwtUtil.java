package com.tourism.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    // 每次启动随机生成签名密钥（流动密钥机制的一部分也用于JWT签名）
    private static final Key SIGNING_KEY = Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS256);
    private static final long EXPIRATION_MS = 1000 * 60 * 60 * 24; // 24小时

    public String generateToken(String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + EXPIRATION_MS);

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(SIGNING_KEY)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return parseClaims(token).getBody().getSubject();
    }

    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private JwtParserBuilder parser() {
        return Jwts.parserBuilder().setSigningKey(SIGNING_KEY);
    }

    private Jws<Claims> parseClaims(String token) {
        return parser().build().parseClaimsJws(token);
    }
}
