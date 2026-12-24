package dev.wassim.lexi.features.auth.service;

import dev.wassim.lexi.features.auth.dto.request.VerifyEmailRequestDTO;
import dev.wassim.lexi.features.user.model.entity.User;

public interface EmailVerificationService {

    void sendVerificationEmail(User user);

    void verifyEmail(VerifyEmailRequestDTO requestDTO);
}
