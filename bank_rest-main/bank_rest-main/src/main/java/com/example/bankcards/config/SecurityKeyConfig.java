package com.example.bankcards.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.SecureRandom;
import java.util.Base64;

@Configuration
public class SecurityKeyConfig {

    @Value("${jwt.secret:}")
    private String jwtSecret;

    @Bean
    public String generateSecureKey() {
        if (jwtSecret == null || jwtSecret.isEmpty() || jwtSecret.equals("changemeverylongsecretkeymin32chars123456789")) {
            // Generate a secure random key
            byte[] key = new byte[32]; // 256 bits
            new SecureRandom().nextBytes(key);
            return Base64.getEncoder().encodeToString(key);
        }
        return jwtSecret;
    }
}
