package com.diary.backend.dto.response;

import com.diary.backend.entity.enums.Role;
import java.util.UUID;

public record AuthResponse(
        String token,
        UUID userId,
        String email,
        String fullName,
        Role role
) {}