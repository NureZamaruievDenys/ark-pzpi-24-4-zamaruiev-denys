package com.diary.backend.dto.request;

import com.diary.backend.entity.enums.ContextMode;
import com.diary.backend.entity.enums.GestureType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record BatchEventRequest(
        @NotBlank(message = "UID пристрою є обов'язковим")
        String deviceUid,

        @NotEmpty(message = "Список подій не може бути порожнім")
        @Valid
        List<SingleEventItem> events
) {
    public record SingleEventItem(
            @NotNull(message = "Час фіксації події (occurredAt) є обов'язковим")
            Instant occurredAt,

            @NotNull(message = "Тип жесту є обов'язковим")
            GestureType gestureType,

            ContextMode contextMode,
            Map<String, Object> imuData
    ) {}
}