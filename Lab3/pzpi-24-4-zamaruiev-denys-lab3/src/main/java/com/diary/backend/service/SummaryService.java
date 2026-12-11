package com.diary.backend.service;

import com.diary.backend.dto.response.DailySummaryResponse;
import com.diary.backend.entity.*;
import com.diary.backend.entity.enums.ReminderStatus;
import com.diary.backend.exception.ConsentRequiredException;
import com.diary.backend.exception.ResourceNotFoundException;
import com.diary.backend.repository.*;
import com.diary.backend.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SummaryService {

    private final UserRepository userRepository;
    private final UserPrivacySettingsRepository privacyRepository;
    private final UserLlmProfileRepository llmProfileRepository;
    private final EventRepository eventRepository;
    private final NoteRepository noteRepository;
    private final DailySummaryRepository summaryRepository;
    private final ReminderDraftRepository reminderRepository;
    private final WellnessAnalyticsService analyticsService;

    @Transactional
    public DailySummaryResponse generateDailySummary(LocalDate date) {
        UUID userId = SecurityUtils.getCurrentUserId();

        UserPrivacySettings privacy = privacyRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("error.user.not_found"));

        if (!privacy.isLlmConsent()) {
            throw new ConsentRequiredException("error.privacy.no_consent");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("error.user.not_found"));

        ZoneId zone = ZoneId.of(user.getTimezone());
        Instant startUtc = date.atStartOfDay(zone).toInstant();
        Instant endUtc = date.plusDays(1).atStartOfDay(zone).toInstant();

        List<Event> dayEvents = eventRepository
                .findAllByUserIdAndOccurredAtBetweenOrderByOccurredAtAsc(userId, startUtc, endUtc);
        List<Note> dayNotes = noteRepository
                .findAllByUserIdAndCreatedAtBetweenOrderByCreatedAtAsc(userId, startUtc, endUtc);

        String customInstruction = llmProfileRepository.findById(userId)
                .map(UserLlmProfile::getCustomInstruction)
                .orElse("");

        // Математичний розрахунок індексу продуктивності та емоційного стану дня
        var metrics = analyticsService.calculateDailyMetrics(dayEvents, dayNotes);

        String summaryText = String.format(
                Locale.US,
                "Дата: %s | Підтверджених подій: %d (Робота: %d, Відновлення: %d) | " +
                        "Середній інтервал фокусу: %.1f хв | Індекс балансу дня: %.1f/100 (%s). " +
                        "Оброблено нотаток: %d. %s",
                date,
                metrics.totalConfirmedEvents(),
                metrics.workEvents(),
                metrics.restAndHealthEvents(),
                metrics.averageFocusIntervalMinutes(),
                metrics.wellnessScore(),
                metrics.computedMood(),
                dayNotes.size(),
                customInstruction.isBlank() ? "" : "Контекст користувача: " + customInstruction
        ).trim();

        DailySummary summary = summaryRepository.findByUserIdAndSummaryDate(userId, date)
                .orElseGet(() -> DailySummary.builder()
                        .user(user)
                        .summaryDate(date)
                        .build());

        summary.setSummaryText(summaryText);
        summary.setOverallMood(metrics.computedMood());
        summary.setGeneratedAt(Instant.now());
        summary = summaryRepository.save(summary);

        List<ReminderDraft> drafts = new ArrayList<>();
        if (metrics.wellnessScore() < 55.0) {
            ReminderDraft draft = ReminderDraft.builder()
                    .user(user)
                    .summary(summary)
                    .title("Запланувати відновлювальну перерву на завтра")
                    .suggestedTime(date.plusDays(1).atTime(10, 0).atZone(zone).toInstant())
                    .status(ReminderStatus.DRAFT)
                    .build();
            drafts.add(reminderRepository.save(draft));
        }

        return DailySummaryResponse.from(summary, drafts);
    }

    @Transactional(readOnly = true)
    public DailySummaryResponse getSummaryByDate(LocalDate date) {
        UUID userId = SecurityUtils.getCurrentUserId();
        DailySummary summary = summaryRepository.findByUserIdAndSummaryDate(userId, date)
                .orElseThrow(() -> new ResourceNotFoundException("error.summary.not_found"));
        List<ReminderDraft> drafts = reminderRepository.findAllBySummaryId(summary.getId());
        return DailySummaryResponse.from(summary, drafts);
    }
}