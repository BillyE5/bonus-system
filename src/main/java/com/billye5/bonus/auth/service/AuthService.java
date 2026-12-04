package com.billye5.bonus.auth.service;

import com.billye5.bonus.auth.dto.LoginRequest;
import com.billye5.bonus.auth.dto.LoginResponse;
import com.billye5.bonus.auth.entity.AppUser;
import com.billye5.bonus.auth.repository.AppUserRepository;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        AppUser user = appUserRepository.findByUsername(request.username())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))   // BCrypt 比對
                // 帳號不存在、密碼錯誤回同一句話：不讓人試出「哪些帳號存在」
                .orElseThrow(() -> new BadCredentialsException("帳號或密碼錯誤"));

        return new LoginResponse(jwtService.createToken(user), "Bearer",
                jwtService.expiresInSeconds(), user.getRole().name());
    }
}
