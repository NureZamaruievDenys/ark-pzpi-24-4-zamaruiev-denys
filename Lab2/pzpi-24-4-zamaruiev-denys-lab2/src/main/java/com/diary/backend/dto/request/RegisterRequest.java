package com.diary.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Email обов'язковий")
        @Email(message = "Некоректний формат email")
        String email,

        @NotBlank(message = "Пароль обов'язковий")
        @Size(min = 6, message = "Пароль повинен містити мінімум 6 символів")
        String password,

        @NotBlank(message = "Ім'я обов'язкове")
        String fullName,

        String timezone,
        String locale
) {}