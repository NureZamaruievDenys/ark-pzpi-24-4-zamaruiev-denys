package com.diary.backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PrivacySettingsRequest(
        @NotNull(message = "Вкажіть согласие на обработку данных через ИИ")
        Boolean llmConsent,

        @NotNull(message = "Вкажіть термін зберігання даних")
        @Min(value = 1, message = "Мінімальний термін зберігання — 1 день")
        @Max(value = 3650, message = "Максимальний термін зберігання — 3650 днів")
        Integer retentionDays,

        @NotNull(message = "Вкажіть флаг автоматичного видалення необроблених даних")
        Boolean autoDeleteRaw
) {}