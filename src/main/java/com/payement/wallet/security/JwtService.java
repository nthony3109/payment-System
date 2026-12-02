package com.payement.wallet.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Service
@Slf4j
public class JwtService {
    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.exp}")
    private long exp;

    //using the secret to generate a signing key
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret); //just to convert the secret into bytes
        return Keys.hmacShaKeyFor(keyBytes); //Creates a cryptographic key of the converted bytes suitable for HMAC signing. HS256 Containing 256 bit of 32bytes
    }

    public String generateToken(UserDetails userDetails) {
        CustomerPrincipal principal = (CustomerPrincipal) userDetails;
        log.info("generating jwt token...");
        String token = Jwts.builder()
                .subject(principal.getUsername())
                .claim("userId", principal.getUser().getId())
                .claim("role", principal.getUser().getRole())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + exp))
                .signWith(getSigningKey(),Jwts.SIG.HS256)
                .compact();
        log.info("Token generated");
        return token;

    }
    public String extractUsername(String token) {
        log.info("extracting username");
        String extractedUsername = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
        log.info("username extraction done");
        return extractedUsername;
    }
    public Long extractUserId(String token) {
        log.info("extracting userId...");
        Object userId = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("userId");
        return ((Number)userId).longValue();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            String username = extractUsername(token);
            return username.equals(userDetails.getUsername());
        } catch (JwtException | IllegalArgumentException e) {
            log.info("invalid token");
            return false;
        }
    }



}
