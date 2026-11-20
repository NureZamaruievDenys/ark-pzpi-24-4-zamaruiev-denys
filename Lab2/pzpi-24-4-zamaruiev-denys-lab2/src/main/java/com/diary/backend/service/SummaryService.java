package com.diary.backend.service;

import com.diary.backend.dto.response.DailySummaryResponse;
import com.diary.backend.entity.*;
import com.diary.backend.entity.enums.EventStatus;
import com.diary.backend.entity.enums.ReminderStatus;
import com.diary.backend.exception.ConsentRequiredException;
import com.diary.backend.exception.ResourceNotFoundException;
import com.diary.backend.repository.*;
import com.diary.backend.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SummaryService {

    private final DailySummaryRepository summaryRepository;
    private final ReminderDraftRepository reminderRepository;
    private final UserPrivacySettingsRepository privacySettingsRepository;
    private final UserLlmProfileRepository llmProfileRepository;
    private final EventRepository eventRepository;
    private final NoteRepository noteRepository;
    private final UserProfileService userProfileService;
    private final LlmIntegrationService llmIntegrationService;

    @Transactional
    public DailySummaryResponse generateSummary(LocalDate date) {
        User user = userProfileService.getCurrentUserEntity();
        UUID userId = user.getId();

        UserPrivacySettings privacy = privacySettingsRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Налаштування приватності не знайдено"));
        if (!privacy.isLlmConsent()) {
            throw new ConsentRequiredException(
                    "Обробка даних через ШІ заборонена. Увімкніть llmConsent у налаштуваннях приватності.");
        }

        ZoneId zoneId = ZoneId.of(user.getTimezone());
        Instant start = date.atStartOfDay(zoneId).toInstant();
        Instant end = date.plusDays(1).atStartOfDay(zoneId).toInstant();

        List<Event> confirmedEvents = eventRepository
                .findAllByUserIdAndStatusAndOccurredAtBetweenOrderByOccurredAtAsc(
                        userId, EventStatus.CONFIRMED, start, end);
        List<Note> notes = noteRepository
                .findAllByUserIdAndCreatedAtBetweenOrderByCreatedAtAsc(userId, start, end);

        String customInstruction = llmProfileRepository.findById(userId)
                .map(UserLlmProfile::getCustomInstruction)
                .orElse("");

        LlmIntegrationService.LlmAnalysisResult analysis = llmIntegrationService.generateDailyAnalysis(
                date, zoneId, customInstruction, confirmedEvents, notes);

        DailySummary summary = summaryRepository.findByUserIdAndSummaryDate(userId, date)
                .orElseGet(() -> DailySummary.builder()
                        .user(user)
                        .summaryDate(date)
                        .build());

        summary.setSummaryText(analysis.summaryText());
        summary.setOverallMood(analysis.overallMood());
        summary.setGeneratedAt(Instant.now());
        summary = summaryRepository.save(summary);

        List<ReminderDraft> oldDrafts = reminderRepository.findAllBySummaryId(summary.getId());
        if (!oldDrafts.isEmpty()) {
            reminderRepository.deleteAll(oldDrafts);
        }

        List<ReminderDraft> savedDrafts = new ArrayList<>();
        for (LlmIntegrationService.ReminderItem item : analysis.reminders()) {
            ReminderDraft draft = ReminderDraft.builder()
                    .user(user)
                    .summary(summary)
                    .title(item.title())
                    .suggestedTime(item.suggestedTime())
                    .status(ReminderStatus.DRAFT)
                    .build();
            savedDrafts.add(reminderRepository.save(draft));
        }

        return DailySummaryResponse.from(summary, savedDrafts);
    }

    public DailySummaryResponse getSummaryByDate(LocalDate date) {
        UUID userId = SecurityUtils.getCurrentUserId();
        DailySummary summary = summaryRepository.findByUserIdAndSummaryDate(userId, date)
                .orElseThrow(() -> new ResourceNotFoundException("Зведення за дату " + date + " ще не сформовано"));

        List<ReminderDraft> drafts = reminderRepository.findAllBySummaryId(summary.getId());
        return DailySummaryResponse.from(summary, drafts);
    }
}