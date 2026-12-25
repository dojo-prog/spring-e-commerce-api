package com.doj0.e_commerce_api.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.common.exception.custom.auth.ExpiredTokenException;
import com.doj0.e_commerce_api.common.exception.custom.auth.InvalidTokenException;
import com.doj0.e_commerce_api.refresh_token.entity.RefreshToken;
import com.doj0.e_commerce_api.refresh_token.repository.RefreshTokenRepository;
import com.doj0.e_commerce_api.user.entity.User;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository; 
    private final SecureRandom secureRandom = new SecureRandom(); 

    @Value("${security.jwt.refresh-expiration}")
    private final long refreshExpiration;

    @Transactional
    public String create(User user) {

        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        String rawToken = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);

        RefreshToken token = new RefreshToken();

        token.setUser(user);
        token.setTokenHash(hash(rawToken));
        token.setExpiresAt(
            Instant.now().plus(refreshExpiration, ChronoUnit.MILLIS)
        );

        refreshTokenRepository.save(token);

        return rawToken;
    }

    @Transactional
    public User rotate(String rawToken) {
        
        RefreshToken token = refreshTokenRepository.findByTokenHash(hash(rawToken))
            .orElseThrow(() -> 
                new InvalidTokenException("Invalid refresh token")
            );

        if (!token.isActive()) {
            throw new ExpiredTokenException(
                "Refresh token expired or revoked"
            );
        }

        User user = token.getUser();
        token.revoke();

        return user; 
    }

    @Transactional
    public void revoke(String rawToken) {

        refreshTokenRepository.findByTokenHash(hash(rawToken))
            .ifPresent(RefreshToken::revoke);
    }    

    // Helper 

    private String hash(String token) {
        try {
            
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            return HexFormat.of().formatHex(
                digest.digest(token.getBytes(StandardCharsets.UTF_8))
            );

        } catch (Exception e) {
            throw new IllegalStateException("Could not hash token", e);
        }
    }
}
