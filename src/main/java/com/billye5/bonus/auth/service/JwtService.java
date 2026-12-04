package com.billye5.bonus.auth.service;

import com.billye5.bonus.auth.entity.AppUser;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/**
 * 簽發 JWT。
 *
 *   header.payload.signature
 *   ──────  ───────  ─────────
 *   HS256   誰、角色、  用伺服器的密鑰算出來；
 *           何時過期   payload 被改過，簽章就對不上
 *
 * payload 只是 Base64，任何人都看得到內容 → 不能放密碼等機密。
 */
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final Duration expiration;

    public JwtService(JwtEncoder jwtEncoder, @Value("${app.jwt.expiration}") Duration expiration) {
        this.jwtEncoder = jwtEncoder;
        this.expiration = expiration;
    }

    public String createToken(AppUser user) {
        Instant now = Instant.now();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer("bonus-system")
                .subject(user.getUsername())
                .issuedAt(now)
                .expiresAt(now.plus(expiration))
                .claim("roles", List.of(user.getRole().name()));
        if (user.getEmployee() != null) {
            claims.claim("employeeId", user.getEmployee().getId());   // 員工查「自己的」資料時用
        }
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }

    public long expiresInSeconds() {
        return expiration.toSeconds();
    }
}
