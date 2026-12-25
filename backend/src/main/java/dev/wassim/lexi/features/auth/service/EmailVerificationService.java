package dev.wassim.lexi.features.auth.service;

import dev.wassim.lexi.features.auth.dto.request.ResendVerificationRequestDTO;
import dev.wassim.lexi.features.auth.dto.request.VerifyEmailRequestDTO;
import dev.wassim.lexi.features.user.model.entity.User;

public interface EmailVerificationService {

    void sendVerificationEmail(User user);

    void resendVerificationEmail(ResendVerificationRequestDTO requestDTO);

    void verifyEmail(VerifyEmailRequestDTO requestDTO);
}
