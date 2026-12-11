package com.diary.backend.dto.response;

import com.diary.backend.entity.GestureMapping;
import com.diary.backend.entity.enums.ContextMode;
import com.diary.backend.entity.enums.GestureType;

import java.util.UUID;

public record GestureMappingResponse(
        UUID id,
        GestureType gestureType,
        ContextMode contextMode,
        String defaultTag
) {
    public static GestureMappingResponse from(GestureMapping mapping) {
        return new GestureMappingResponse(
                mapping.getId(),
                mapping.getGestureType(),
                mapping.getContextMode(),
                mapping.getDefaultTag()
        );
    }
}