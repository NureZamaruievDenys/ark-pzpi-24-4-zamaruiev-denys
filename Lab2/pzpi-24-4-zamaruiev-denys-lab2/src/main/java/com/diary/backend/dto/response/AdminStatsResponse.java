package com.diary.backend.dto.response;

public record AdminStatsResponse(
        long totalUsers,
        long activeUsers,
        long totalDevices,
        long totalEvents,
        long totalNotes,
        long totalSummaries
) {}