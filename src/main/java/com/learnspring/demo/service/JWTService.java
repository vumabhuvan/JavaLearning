package com.learnspring.demo.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Service
public class JWTService {

    @Value("${app.jwt.secret}")
    private String secretKey;
    public String generateToken(String username)
    {
        Map<Object, Object> claim = new HashMap<>();
        return Jwts.builder().claims().subject(username).issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 30L * 60 * 1000)).and().signWith(getKey()).compact();

        //return "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiYWRtaW4iOnRydWUsImlhdCI6MTUxNjIzOTAyMn0.KMUFsIDTnFmyG3nMiGM6H9FNFUROf3wh7SmqJp-QV30";
    }

    private Key getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(Objects.requireNonNull(secretKey, "app.jwt.secret must be configured"));
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET must be Base64 for at least 32 random bytes (256 bits)");
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUserName(String token) {
        return Jwts.parser().verifyWith((javax.crypto.SecretKey) getKey()).build()
                .parseSignedClaims(token).getPayload().getSubject();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            var claims = Jwts.parser().verifyWith((javax.crypto.SecretKey) getKey()).build()
                    .parseSignedClaims(token).getPayload();
            return claims.getSubject().equals(userDetails.getUsername())
                    && claims.getExpiration().after(new Date());
        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException ex) {
            return false;
        }
    }
}
