package dev.wassim.lexi.features.auth.controller;

import dev.wassim.lexi.features.auth.dto.request.ResendVerificationRequestDTO;
import dev.wassim.lexi.features.auth.dto.request.VerifyEmailRequestDTO;
import dev.wassim.lexi.features.auth.service.EmailVerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class EmailVerificationController {

    private final EmailVerificationService emailVerificationService;

    @PostMapping("/resend-verification")
    public ResponseEntity<Void> resendVerification(
        @Valid @RequestBody ResendVerificationRequestDTO requestDTO
    ) {
        emailVerificationService.resendVerificationEmail(requestDTO);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

    @PostMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(
        @Valid @RequestBody VerifyEmailRequestDTO requestDTO
    ) {
        emailVerificationService.verifyEmail(requestDTO);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }
}
