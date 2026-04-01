package com.protfolio.api.demo.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;

@Service
public class JwtService {
    
    private final Key key;

    public JwtService(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    // 有効期限（1時間）
    private final long EXPIRATION_TIME = 1000 * 60 * 60;

    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email) // ← 誰のトークンか
                .setIssuedAt(new Date()) // 発行時刻
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // 有効期限
                .signWith(key, SignatureAlgorithm.HS256) // 署名
                .compact(); // ← これでStringになる
    }

    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public boolean isTokenValid(String token, String email) {
        try {
            String username = extractUsername(token);
            return username.equals(email);
        } catch (JwtException | IllegalArgumentException e) {
            return  false;
        }
    }
}
