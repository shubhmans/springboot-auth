package com.streamlineideas.springbootauth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@Tag(name = "User", description = "User-only endpoints")
public class UserController {

    @GetMapping("/hello")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "User hello", description = "Simple endpoint requiring ROLE_USER")
    public String userHello() {
        return "Hello, user! This endpoint requires ROLE_USER.";
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "User profile", description = "Return basic profile info (placeholder)")
    public String profile() {
        return "User profile info (placeholder)";
    }
}
