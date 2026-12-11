package com.diary.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateProfileRequest(
        @NotBlank(message = "Ім'я не може бути порожнім")
        String fullName,

        @NotBlank(message = "Часовий пояс обов'язковий")
        String timezone,

        @NotBlank(message = "Локаль обов'язкова")
        String locale
) {}