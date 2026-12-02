package com.b2b.learning.identity.web;

import com.b2b.learning.identity.service.JwtService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigInteger;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class JwksController {

    private final JwtService jwtService;

    public JwksController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @GetMapping("/jwks")
    public Map<String, Object> jwks() {
        RSAPublicKey pub = (RSAPublicKey) jwtService.getPublicKey();
        Map<String, Object> key = Map.of(
            "kty", "RSA",
            "use", "sig",
            "alg", "RS256",
            "kid", "1",
            "n", encodeUnsigned(pub.getModulus()),
            "e", encodeUnsigned(pub.getPublicExponent())
        );
        return Map.of("keys", List.of(key));
    }

    private static String encodeUnsigned(BigInteger value) {
        byte[] bytes = value.toByteArray();
        // BigInteger.toByteArray() may prepend a 0x00 sign byte — strip it
        int start = 0;
        while (start < bytes.length - 1 && bytes[start] == 0) {
            start++;
        }
        if (start > 0) {
            byte[] trimmed = new byte[bytes.length - start];
            System.arraycopy(bytes, start, trimmed, 0, trimmed.length);
            bytes = trimmed;
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
