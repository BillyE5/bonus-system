package com.billye5.bonus.auth.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,        // 固定是 Bearer：之後請求帶 Authorization: Bearer <token>
        long expiresIn,          // 幾秒後過期
        String role) {
}
