package com.streamlineideas.springbootauth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Admin-only endpoints")
public class AdminController {

    @GetMapping("/hello")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin hello", description = "Simple endpoint requiring ROLE_ADMIN")
    public String adminHello() {
        return "Hello, admin! This endpoint requires ROLE_ADMIN.";
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List users", description = "Return list of users (placeholder)")
    public String listUsers() {
        return "Return list of users (placeholder)";
    }
}
