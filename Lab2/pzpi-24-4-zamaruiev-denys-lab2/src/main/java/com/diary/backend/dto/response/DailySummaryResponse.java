package com.diary.backend.dto.response;

import com.diary.backend.entity.DailySummary;
import com.diary.backend.entity.ReminderDraft;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record DailySummaryResponse(
        UUID id,
        LocalDate summaryDate,
        String summaryText,
        String overallMood,
        Instant generatedAt,
        List<ReminderDraftResponse> reminders
) {
    public static DailySummaryResponse from(DailySummary summary, List<ReminderDraft> drafts) {
        return new DailySummaryResponse(
                summary.getId(),
                summary.getSummaryDate(),
                summary.getSummaryText(),
                summary.getOverallMood(),
                summary.getGeneratedAt(),
                drafts.stream().map(ReminderDraftResponse::from).toList()
        );
    }
}