package com.diary.backend.dto.request;

import com.diary.backend.entity.enums.EventStatus;
import com.diary.backend.entity.enums.GestureType;
import io.swagger.v3.oas.annotations.Parameter;

import java.time.LocalDate;

public record EventFilter(
        @Parameter(description = "Дата у часовому поясі користувача (YYYY-MM-DD)")
        LocalDate date,

        @Parameter(description = "Фільтр за тегом (наприклад, #Кава)")
        String tag,

        @Parameter(description = "Статус підтвердження події")
        EventStatus status,

        @Parameter(description = "Фільтр за типом жесту")
        GestureType gestureType
) {}