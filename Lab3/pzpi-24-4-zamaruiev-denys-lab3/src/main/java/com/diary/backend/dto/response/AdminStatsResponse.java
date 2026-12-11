package com.diary.backend.dto.response;

import java.time.Instant;

public record AdminStatsResponse(
        long totalUsers,
        long activeUsers,
        long totalDevices,
        long totalEvents,
        long confirmedEvents,
        long pendingEvents,
        long totalNotes,
        long totalSummaries,
        double confirmationRatePercent,
        Instant generatedAtUtc
) {}