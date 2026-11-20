package com.diary.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public record LlmInstructionRequest(
        String customInstruction,

        @NotNull(message = "Час генерації зведення є обов'язковим")
        LocalTime summaryTime
) {}