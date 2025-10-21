package com.streamlineideas.springbootauth.controller;

import com.streamlineideas.springbootauth.model.Role;
import com.streamlineideas.springbootauth.model.User;
import com.streamlineideas.springbootauth.model.RefreshToken;
import com.streamlineideas.springbootauth.payload.*;
import com.streamlineideas.springbootauth.payload.AuthRequest;
import com.streamlineideas.springbootauth.payload.AuthResponse;
import com.streamlineideas.springbootauth.payload.RefreshRequest;
import com.streamlineideas.springbootauth.payload.RegisterRequest;
import com.streamlineideas.springbootauth.repository.UserRepository;
import com.streamlineideas.springbootauth.repository.RefreshTokenRepository;
import com.streamlineideas.springbootauth.security.JwtService;
import com.streamlineideas.springbootauth.service.CustomUserDetailsService;
import com.streamlineideas.springbootauth.exception.BadRequestException;
import com.streamlineideas.springbootauth.exception.ResourceNotFoundException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Endpoints for registering, logging in, refreshing tokens and logout")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    CustomUserDetailsService userDetailsService;

    @Autowired
    JwtService jwtService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    RefreshTokenRepository refreshTokenRepository;

    @Autowired
    BCryptPasswordEncoder passwordEncoder;

    private final long refreshTokenValidityDays = 7;

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate user and return an access token and a refresh token")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        } catch (BadCredentialsException ex) {
            throw new BadRequestException("Invalid credentials");
        }
        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        final String accessToken = jwtService.generateAccessToken(userDetails.getUsername(), userDetails.getAuthorities());

        // create refresh token
        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(userRepository.findByUsername(userDetails.getUsername()).orElseThrow(() -> new ResourceNotFoundException("User not found")))
                .expiryDate(Instant.now().plus(refreshTokenValidityDays, ChronoUnit.DAYS))
                .build();
        refreshTokenRepository.save(refreshToken);

        return ResponseEntity.ok(AuthResponse.builder().accessToken(accessToken).refreshToken(refreshToken.getToken()).build());
    }

    @PostMapping("/register")
    @Operation(summary = "Register", description = "Register a new user (default role USER)")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new BadRequestException("Username already exists");
        }
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        Set<Role> roles = new HashSet<>();
        roles.add(Role.ROLE_USER);
        if (request.getRole() != null && request.getRole().equalsIgnoreCase("ADMIN")) {
            // NOTE: in production restrict admin registration
            roles.add(Role.ROLE_ADMIN);
        }
        user.setRoles(roles);
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "User created"));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Exchange refresh token for a new access token")
    public ResponseEntity<Map<String, String>> refresh(@Valid @RequestBody RefreshRequest req) {
        var found = refreshTokenRepository.findByToken(req.getRefreshToken());
        if (found.isEmpty()) {
            throw new BadRequestException("Invalid refresh token");
        }
        RefreshToken refreshToken = found.get();
        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new BadRequestException("Refresh token expired");
        }
        User user = refreshToken.getUser();
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String newAccessToken = jwtService.generateAccessToken(user.getUsername(), userDetails.getAuthorities());
        return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Revoke provided refresh token")
    public ResponseEntity<Map<String, String>> logout(@Valid @RequestBody RefreshRequest req) {
        refreshTokenRepository.findByToken(req.getRefreshToken()).ifPresent(rt -> refreshTokenRepository.delete(rt));
        return ResponseEntity.ok(Map.of("message", "Logged out (refresh token revoked)"));
    }
}
