package com.doj0.e_commerce_api.auth.service;

import com.doj0.e_commerce_api.user.repository.UserRepository;
import java.util.Locale;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.auth.dto.request.LoginRequest;
import com.doj0.e_commerce_api.auth.dto.request.RefreshTokenRequest;
import com.doj0.e_commerce_api.auth.dto.request.RegisterRequest;
import com.doj0.e_commerce_api.auth.dto.response.AuthResponse;
import com.doj0.e_commerce_api.auth.dto.response.TokenResponse;
import com.doj0.e_commerce_api.cart.entity.Cart;
import com.doj0.e_commerce_api.cart.repository.CartRepository;
import com.doj0.e_commerce_api.common.exception.custom.user.EmailAlreadyExistsException;
import com.doj0.e_commerce_api.security.model.CustomUserDetails;
import com.doj0.e_commerce_api.security.service.JwtService;
import com.doj0.e_commerce_api.user.entity.User;
import com.doj0.e_commerce_api.user.mapper.UserMapper;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;

    private final UserMapper userMapper;

    @Transactional
    public AuthResponse register(
        RegisterRequest req
    ) {
        String email = req.getEmail().trim()
            .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(
                "Email already used"
            );
        }

        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException(
                "Passwords don\'t match"
            );
        }

        User user = new User();

        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        
        User saved = userRepository.save(user);

        Cart cart = new Cart();
        cart.setUser(saved);

        cartRepository.save(cart);

        return new AuthResponse(
            userMapper.toResponse(user), 
            generateTokens(saved)
        );
    }

    @Transactional
    public AuthResponse login(
        LoginRequest req
    ) {

        String email = req.getEmail().trim()
            .toLowerCase(Locale.ROOT);

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                req.getEmail(),
                req.getPassword()
            )
        );

        CustomUserDetails userDetails =
            (CustomUserDetails) userDetailsService.loadUserByUsername(email);        

        User user = userDetails.getUser();

        return new AuthResponse(
            userMapper.toResponse(user),
            generateTokens(user)
        );
    }

    @Transactional
    public TokenResponse refresh(
        RefreshTokenRequest req 
    ) {

        User user = refreshTokenService.rotate(req.getRefreshToken());
        return generateTokens(user);
    }

    @Transactional
    public void logout(
        RefreshTokenRequest req
     ) {

        refreshTokenService.revoke(
            req.getRefreshToken()
        );
    }

    // Helper

    private TokenResponse generateTokens(User user) {

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());

        String accessToken = jwtService.generateAccessToken(userDetails);

        String refreshToken = refreshTokenService.create(user);

        return new TokenResponse(
            accessToken,
            refreshToken,
            "Bearer"
        );
    }
}
