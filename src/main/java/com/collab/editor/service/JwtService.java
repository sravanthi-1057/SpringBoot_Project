package com.collab.editor.service;

import java.security.Key;
import java.util.Date;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private static final String SECRET_KEY =
        "MySuperSecretKeyForCollaborativeEditorProject2026";

    private final Key signingKey =
        Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    public String generateToken(String email) {

        long currentTime = System.currentTimeMillis();

        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date(currentTime))
                .expiration(new Date(currentTime + 86400000))
                .signWith(signingKey)
                .compact();
    }
}
