package com.b2b.learning.learning.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Component
public class IdentityJwksClient {

    private static final Logger log = LoggerFactory.getLogger(IdentityJwksClient.class);

    @Value("${app.identity.jwks-uri}")
    private String jwksUri;

    private final RestTemplate restTemplate = new RestTemplate();
    private volatile PublicKey cachedKey;

    public PublicKey getPublicKey() {
        if (cachedKey == null) {
            synchronized (this) {
                if (cachedKey == null) {
                    cachedKey = fetchPublicKey();
                }
            }
        }
        return cachedKey;
    }

    @SuppressWarnings("unchecked")
    private PublicKey fetchPublicKey() {
        try {
            Map<String, Object> jwks = restTemplate.getForObject(jwksUri, Map.class);
            List<Map<String, Object>> keys = (List<Map<String, Object>>) jwks.get("keys");
            Map<String, Object> first = keys.get(0);

            byte[] nBytes = Base64.getUrlDecoder().decode((String) first.get("n"));
            byte[] eBytes = Base64.getUrlDecoder().decode((String) first.get("e"));

            BigInteger modulus = new BigInteger(1, nBytes);
            BigInteger exponent = new BigInteger(1, eBytes);

            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePublic(new RSAPublicKeySpec(modulus, exponent));
        } catch (Exception e) {
            log.warn("Failed to fetch JWKS from identity-service at {}: {}", jwksUri, e.getMessage());
            return null;
        }
    }

    // Called when identity-service restarts (new key pair) — clears the cache so the next
    // request triggers a fresh fetch.
    public void invalidate() {
        synchronized (this) {
            cachedKey = null;
        }
    }
}
