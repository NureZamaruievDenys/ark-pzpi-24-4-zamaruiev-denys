package com.diary.backend.dto.response;

import com.diary.backend.entity.UserLlmProfile;

import java.time.LocalTime;
import java.util.UUID;

public record LlmProfileResponse(
        UUID userId,
        String customInstruction,
        LocalTime summaryTime
) {
    public static LlmProfileResponse from(UserLlmProfile profile) {
        return new LlmProfileResponse(
                profile.getUserId(),
                profile.getCustomInstruction(),
                profile.getSummaryTime()
        );
    }
}