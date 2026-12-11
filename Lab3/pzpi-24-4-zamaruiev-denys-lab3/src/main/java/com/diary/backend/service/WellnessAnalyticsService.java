package com.diary.backend.service;

import com.diary.backend.entity.Event;
import com.diary.backend.entity.Note;
import com.diary.backend.entity.enums.ContextMode;
import com.diary.backend.entity.enums.EventStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class WellnessAnalyticsService {

    public record DailyMetrics(
            int totalConfirmedEvents,
            long workEvents,
            long restAndHealthEvents,
            double averageFocusIntervalMinutes,
            double wellnessScore,
            String computedMood
    ) {}

    public DailyMetrics calculateDailyMetrics(List<Event> events, List<Note> notes) {
        List<Event> confirmed = events.stream()
                .filter(e -> e.getStatus() == EventStatus.CONFIRMED)
                .sorted(Comparator.comparing(Event::getOccurredAt))
                .toList();

        int total = confirmed.size();
        long workCount = confirmed.stream()
                .filter(e -> e.getContextMode() == ContextMode.WORK)
                .count();
        long recoveryCount = confirmed.stream()
                .filter(e -> e.getContextMode() == ContextMode.SPORT || e.getContextMode() == ContextMode.DEFAULT)
                .count();

        double avgIntervalMin = 0.0;
        if (confirmed.size() > 1) {
            long totalSeconds = 0;
            for (int i = 1; i < confirmed.size(); i++) {
                totalSeconds += Duration.between(
                        confirmed.get(i - 1).getOccurredAt(),
                        confirmed.get(i).getOccurredAt()
                ).getSeconds();
            }
            avgIntervalMin = Math.round(((totalSeconds / 60.0) / (confirmed.size() - 1)) * 10.0) / 10.0;
        }

        double balanceRatio = (workCount + recoveryCount) == 0
                ? 0.5
                : 1.0 - ((double) Math.abs(workCount - recoveryCount) / (workCount + recoveryCount));

        double sentimentSum = notes.stream().mapToDouble(this::mapSentimentWeight).sum();
        double normalizedSentiment = notes.isEmpty()
                ? 0.5
                : Math.max(0.0, Math.min(1.0, 0.5 + (sentimentSum / (2.0 * notes.size()))));

        double activityComponent = Math.min(1.0, total / 8.0) * 40.0;
        double balanceComponent = balanceRatio * 35.0;
        double sentimentComponent = normalizedSentiment * 25.0;
        double score = Math.round((activityComponent + balanceComponent + sentimentComponent) * 10.0) / 10.0;

        String mood = classifyMood(score, normalizedSentiment);
        return new DailyMetrics(total, workCount, recoveryCount, avgIntervalMin, score, mood);
    }

    private double mapSentimentWeight(Note note) {
        if (note.getSentiment() == null) return 0.0;
        return switch (note.getSentiment().name().toUpperCase(Locale.ROOT)) {
            case "POSITIVE" -> 1.0;
            case "NEGATIVE", "STRESS" -> -1.0;
            default -> 0.0;
        };
    }

    private String classifyMood(double score, double sentiment) {
        if (score >= 75.0 && sentiment >= 0.6) return "PRODUCTIVE_AND_BALANCED";
        if (score >= 55.0) return "MODERATE_FOCUS";
        if (sentiment < 0.35) return "HIGH_STRESS_DETECTED";
        return "LOW_ACTIVITY";
    }
}