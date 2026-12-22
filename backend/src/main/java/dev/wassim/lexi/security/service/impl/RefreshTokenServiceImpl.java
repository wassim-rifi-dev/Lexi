package dev.wassim.lexi.security.service.impl;

import dev.wassim.lexi.security.properties.SecurityProperties;
import dev.wassim.lexi.security.repository.RefreshTokenRepository;
import dev.wassim.lexi.security.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final SecurityProperties securityProperties;

    private final RefreshTokenRepository refreshTokenRepository;
}
