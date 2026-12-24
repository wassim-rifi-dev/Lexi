package dev.wassim.lexi.features.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VerifyEmailRequestDTO(

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @NotBlank(message = "Token is required")
        @Pattern(
                regexp = "^[a-zA-Z0-9]{6}$",
                message = "Token must be exactly 6 alphanumeric characters"
        )
        @Size(min = 6, max = 6, message = "Token must be 6 characters")
        String token
) {
}
