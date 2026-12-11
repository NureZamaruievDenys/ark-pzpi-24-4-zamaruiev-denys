package com.diary.backend.dto.response;

import java.time.Instant;

public record SecurityAuditResponse(
        String jwtAlgorithm,
        long tokenTtlSeconds,
        boolean tlsRecommended,
        boolean gdprCascadeEnabled,
        long usersWithLlmConsent,
        Instant checkedAtUtc
) {}