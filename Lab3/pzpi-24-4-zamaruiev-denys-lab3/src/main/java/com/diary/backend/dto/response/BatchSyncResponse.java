package com.diary.backend.dto.response;

public record BatchSyncResponse(
        int receivedCount,
        int savedCount,
        int duplicatesSkipped
) {}