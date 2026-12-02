package com.b2b.learning.learning.service;

import com.b2b.learning.learning.config.IdentityJwksClient;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

import java.security.PublicKey;

@Service
public class JwtVerifierService {

    private final IdentityJwksClient jwksClient;

    public JwtVerifierService(IdentityJwksClient jwksClient) {
        this.jwksClient = jwksClient;
    }

    public Claims verify(String token) {
        PublicKey publicKey = jwksClient.getPublicKey();
        if (publicKey == null) {
            throw new JwtException("JWKS public key unavailable — identity-service may be down");
        }
        return Jwts.parser()
            .verifyWith(publicKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}
