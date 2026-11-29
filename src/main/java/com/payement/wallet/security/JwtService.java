package com.payement.wallet.security;

import org.springframework.beans.factory.annotation.Value;

import javax.crypto.SecretKey;

public class JwtService {
    @Value("${jwt.secret}")
    private String secret;

    private SecretKey getSigningKey() {

    }
}
