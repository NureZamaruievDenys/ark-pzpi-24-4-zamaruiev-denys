package com.diary.backend.dto.response;

import com.diary.backend.entity.enums.ContextMode;
import com.diary.backend.entity.enums.GestureType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SystemBackupResponse(
        String backupVersion,
        Instant createdAtUtc,
        long usersCount,
        long devicesCount,
        long mappingsCount,
        List<MappingSnapshot> gestureMappingsSnapshot
) {
    public record MappingSnapshot(
            UUID id,
            UUID userId,
            GestureType gestureType,
            ContextMode contextMode,
            String defaultTag
    ) {}
}