package com.digital.library.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey signingKey;

    private final long expirationMs;

    //Initialize JWT secret key
    public JwtService(
            @Value("${app.jwt.secret}")String secret,
            @Value("${app.jwt.expiration-ms}")long expirationMs) {


        this.signingKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );

        this.expirationMs = expirationMs;
    }

    //Generate JWT token
    public String generateToken(UserDetails userDetails ) {

        Date issuedAt = new Date();

        Date expiration = new Date(
                issuedAt.getTime() + expirationMs
        );

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(signingKey)
                .compact();
    }

    //extract username/email from JWT
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    //Extract expiration date from JWT
    public Date extractExpiration(String token) {

        return extractAllClaims(token).getExpiration();
    }


    //Validation JWT token
    public boolean isTokenValid(
            String token, UserDetails userDetails) {

        try {
            String username = extractUsername(token);

            Date expiration = extractExpiration(token);

            return username.equals(userDetails.getUsername())
                    && expiration.after(new Date());
        }
        catch (JwtException | IllegalArgumentException exception) {

            return false;
        }
    }

    //Extract all claims from JWT
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

    }
}
