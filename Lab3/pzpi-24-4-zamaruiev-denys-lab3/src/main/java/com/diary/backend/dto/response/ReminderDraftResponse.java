package com.diary.backend.dto.response;

import com.diary.backend.entity.ReminderDraft;
import com.diary.backend.entity.enums.ReminderStatus;

import java.time.Instant;
import java.util.UUID;

public record ReminderDraftResponse(
        UUID id,
        UUID summaryId,
        String title,
        Instant suggestedTime,
        ReminderStatus status
) {
    public static ReminderDraftResponse from(ReminderDraft draft) {
        return new ReminderDraftResponse(
                draft.getId(),
                draft.getSummary().getId(),
                draft.getTitle(),
                draft.getSuggestedTime(),
                draft.getStatus()
        );
    }
}