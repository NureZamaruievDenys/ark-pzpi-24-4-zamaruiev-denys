package com.diary.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email обов'язковий")
        @Email(message = "Некоректний формат email")
        String email,

        @NotBlank(message = "Пароль обов'язковий")
        String password
) {}