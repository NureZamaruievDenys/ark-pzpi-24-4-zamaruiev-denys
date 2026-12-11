package com.diary.backend.dto.request;

import com.diary.backend.entity.enums.ContextMode;
import com.diary.backend.entity.enums.GestureType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GestureMappingRequest(
        @NotNull(message = "Тип жесту є обов'язковим")
        GestureType gestureType,

        @NotNull(message = "Контекстний режим є обов'язковим")
        ContextMode contextMode,

        @NotBlank(message = "Тег за замовчуванням є обов'язковим")
        String defaultTag
) {}