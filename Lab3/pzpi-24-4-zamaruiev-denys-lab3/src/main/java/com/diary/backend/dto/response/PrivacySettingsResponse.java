package com.diary.backend.dto.response;

import com.diary.backend.entity.UserPrivacySettings;

import java.time.Instant;
import java.util.UUID;

public record PrivacySettingsResponse(
        UUID userId,
        boolean llmConsent,
        Integer retentionDays,
        boolean autoDeleteRaw,
        Instant updatedAt
) {
    public static PrivacySettingsResponse from(UserPrivacySettings settings) {
        return new PrivacySettingsResponse(
                settings.getUserId(),
                settings.isLlmConsent(),
                settings.getRetentionDays(),
                settings.isAutoDeleteRaw(),
                settings.getUpdatedAt()
        );
    }
}