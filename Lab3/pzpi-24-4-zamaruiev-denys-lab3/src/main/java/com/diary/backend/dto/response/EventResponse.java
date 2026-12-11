package com.diary.backend.dto.response;

import com.diary.backend.entity.Event;
import com.diary.backend.entity.enums.ContextMode;
import com.diary.backend.entity.enums.EventStatus;
import com.diary.backend.entity.enums.GestureType;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record EventResponse(
        UUID id,
        UUID deviceId,
        String deviceName,
        Instant occurredAt,
        GestureType gestureType,
        ContextMode contextMode,
        Map<String, Object> imuData,
        String suggestedTag,
        String confirmedTag,
        EventStatus status,
        Instant createdAt
) {
    public static EventResponse from(Event event) {
        return new EventResponse(
                event.getId(),
                event.getDevice().getId(),
                event.getDevice().getDeviceName(),
                event.getOccurredAt(),
                event.getGestureType(),
                event.getContextMode(),
                event.getImuData(),
                event.getSuggestedTag(),
                event.getConfirmedTag(),
                event.getStatus(),
                event.getCreatedAt()
        );
    }
}