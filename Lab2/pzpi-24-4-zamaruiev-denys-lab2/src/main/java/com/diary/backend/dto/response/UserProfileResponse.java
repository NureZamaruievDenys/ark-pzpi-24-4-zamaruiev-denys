package com.diary.backend.dto.response;

import com.diary.backend.entity.User;
import com.diary.backend.entity.enums.Role;

import java.time.Instant;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String email,
        String fullName,
        Role role,
        String timezone,
        String locale,
        boolean isActive,
        Instant createdAt
) {
    public static UserProfileResponse from(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getTimezone(),
                user.getLocale(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}