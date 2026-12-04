package com.billye5.bonus.auth.controller;

import com.billye5.bonus.auth.dto.LoginRequest;
import com.billye5.bonus.auth.dto.LoginResponse;
import com.billye5.bonus.auth.service.AuthService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")                    // 不用 token 就能呼叫（SecurityConfig 放行）
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
