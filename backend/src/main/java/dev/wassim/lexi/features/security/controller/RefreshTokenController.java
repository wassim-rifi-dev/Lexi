package dev.wassim.lexi.features.security.controller;

import dev.wassim.lexi.features.security.dto.response.RotatedRefreshToken;
import dev.wassim.lexi.features.security.properties.SecurityProperties;
import dev.wassim.lexi.features.security.service.JwtService;
import dev.wassim.lexi.features.security.service.RefreshTokenService;
import dev.wassim.lexi.features.user.model.entity.User;
import dev.wassim.lexi.features.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class RefreshTokenController {
    private final RefreshTokenService refreshTokenService;

    private final UserService userService;

    private final JwtService jwtService;

    private final SecurityProperties securityProperties;

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refresh(
        @CookieValue(name = "refresh_token", required = false) String raw
    ) {

        if (raw == null || raw.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        RotatedRefreshToken rotation = refreshTokenService.verifyAndRotateRefreshToken(raw);

        User user = userService.getUserByEmail(rotation.email());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(rotation.refreshToken(), securityProperties.refreshTokenTtl()))
                .body(Map.of("accessToken", jwtService.generateAccessToken(user)));
    }

    private static String cookie(String value, Duration maxAge) {
        return ResponseCookie.from("refresh_token", value)
                .httpOnly(true).secure(true).sameSite("Strict")
                .path("/api/auth").maxAge(maxAge)
                .build().toString();
    }
}
