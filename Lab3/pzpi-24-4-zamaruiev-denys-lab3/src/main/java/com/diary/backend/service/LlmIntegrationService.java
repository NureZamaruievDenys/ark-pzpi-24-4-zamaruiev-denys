package com.diary.backend.service;

import com.diary.backend.entity.Event;
import com.diary.backend.entity.Note;
import com.diary.backend.entity.enums.Sentiment;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LlmIntegrationService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.llm.mode:mock}")
    private String llmMode;

    @Value("${app.llm.api-url:}")
    private String apiUrl;

    @Value("${app.llm.api-key:}")
    private String apiKey;

    @Value("${app.llm.model:local-mock}")
    private String model;

    public record ReminderItem(String title, Instant suggestedTime) {}

    public record LlmAnalysisResult(
            String summaryText,
            String overallMood,
            List<ReminderItem> reminders
    ) {}

    public LlmAnalysisResult generateDailyAnalysis(
            LocalDate date,
            ZoneId zoneId,
            String customInstruction,
            List<Event> confirmedEvents,
            List<Note> notes
    ) {
        if ("live".equalsIgnoreCase(llmMode)) {
            try {
                return callExternalLlm(date, zoneId, customInstruction, confirmedEvents, notes);
            } catch (Exception ex) {
                log.warn("Не вдалося звернутися до зовнішнього LLM API ({}), виконується перехід у локальний режим: {}",
                        apiUrl, ex.getMessage());
            }
        }
        return generateLocalSummary(date, zoneId, customInstruction, confirmedEvents, notes);
    }

    private LlmAnalysisResult callExternalLlm(
            LocalDate date,
            ZoneId zoneId,
            String customInstruction,
            List<Event> events,
            List<Note> notes
    ) throws Exception {
        String prompt = buildPrompt(date, zoneId, customInstruction, events, notes);

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content",
                                "Ти персональний ШІ-асистент щоденника подій. Відповідай українською мовою у форматі JSON з полями: summaryText, overallMood, reminders (масив об'єктів {title, hoursFromNow})."),
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.4
        );

        String rawResponse = restClient.post()
                .uri(apiUrl)
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);

        JsonNode root = objectMapper.readTree(rawResponse);
        String content = root.path("choices").get(0).path("message").path("content").asText();
        String cleanedJson = content.replaceAll("```json", "").replaceAll("```", "").trim();

        JsonNode parsed = objectMapper.readTree(cleanedJson);
        String summaryText = parsed.path("summaryText").asText("Підсумок дня сформовано.");
        String overallMood = parsed.path("overallMood").asText("Нейтральний");

        List<ReminderItem> reminders = new ArrayList<>();
        if (parsed.has("reminders") && parsed.get("reminders").isArray()) {
            for (JsonNode node : parsed.get("reminders")) {
                String title = node.path("title").asText();
                int hours = node.path("hoursFromNow").asInt(12);
                if (!title.isBlank()) {
                    reminders.add(new ReminderItem(title, Instant.now().plus(hours, ChronoUnit.HOURS)));
                }
            }
        }
        return new LlmAnalysisResult(summaryText, overallMood, reminders);
    }

    private LlmAnalysisResult generateLocalSummary(
            LocalDate date,
            ZoneId zoneId,
            String customInstruction,
            List<Event> events,
            List<Note> notes
    ) {
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm").withZone(zoneId);
        StringBuilder sb = new StringBuilder();
        sb.append("Зведення за ").append(date).append(".\n\n");

        if (events.isEmpty() && notes.isEmpty()) {
            sb.append("За цей день підтверджених подій з браслета та текстових нотаток не зафіксовано.");
            return new LlmAnalysisResult(sb.toString(), "Спокійний / Немає даних", List.of());
        }

        if (!events.isEmpty()) {
            Map<String, Long> tagCounts = events.stream()
                    .collect(Collectors.groupingBy(Event::getConfirmedTag, Collectors.counting()));
            sb.append("• Зафіксовано подій із браслета: ").append(events.size()).append(". ");
            String tagsSummary = tagCounts.entrySet().stream()
                    .map(e -> e.getKey() + " (" + e.getValue() + " раз.)")
                    .collect(Collectors.joining(", "));
            sb.append("Основні активності: ").append(tagsSummary).append(".\n");
        }

        List<ReminderItem> reminders = new ArrayList<>();
        if (!notes.isEmpty()) {
            sb.append("• Залишено нотаток: ").append(notes.size()).append(".\n");
            for (Note note : notes) {
                String timeStr = timeFmt.format(note.getCreatedAt());
                sb.append("  - [").append(timeStr).append("] ").append(note.getContentText()).append("\n");

                String lower = note.getContentText().toLowerCase();
                if (lower.contains("подзвонити") || lower.contains("купити") || lower.contains("зробити")
                        || lower.contains("завтра") || lower.contains("нагадати")) {
                    reminders.add(new ReminderItem(
                            "Завдання із нотатки: " + note.getContentText(),
                            Instant.now().plus(14, ChronoUnit.HOURS)
                    ));
                }
            }
        }

        if (customInstruction != null && !customInstruction.isBlank()) {
            sb.append("\nВраховано персональне правило користувача: «").append(customInstruction.trim()).append("».");
        }

        String mood = calculateMood(notes, events);
        return new LlmAnalysisResult(sb.toString().trim(), mood, reminders);
    }

    private String calculateMood(List<Note> notes, List<Event> events) {
        long stressCount = notes.stream().filter(n -> n.getSentiment() == Sentiment.STRESS).count()
                + events.stream().filter(e -> e.getConfirmedTag() != null && e.getConfirmedTag().toLowerCase().contains("стрес")).count();
        long positiveCount = notes.stream().filter(n -> n.getSentiment() == Sentiment.POSITIVE).count();

        if (stressCount > positiveCount) {
            return "Підвищене навантаження / Стрес";
        }
        if (positiveCount > 0) {
            return "Продуктивний та позитивний";
        }
        return "Збалансований / Нейтральний";
    }

    private String buildPrompt(
            LocalDate date,
            ZoneId zoneId,
            String customInstruction,
            List<Event> events,
            List<Note> notes
    ) {
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm").withZone(zoneId);
        StringBuilder sb = new StringBuilder();
        sb.append("Дата: ").append(date).append("\n");
        if (customInstruction != null && !customInstruction.isBlank()) {
            sb.append("Правила користувача: ").append(customInstruction).append("\n");
        }
        sb.append("Підтверджені події з браслета:\n");
        for (Event e : events) {
            sb.append("- ").append(timeFmt.format(e.getOccurredAt()))
                    .append(" | Жест: ").append(e.getGestureType())
                    .append(" | Тег: ").append(e.getConfirmedTag()).append("\n");
        }
        sb.append("Нотатки:\n");
        for (Note n : notes) {
            sb.append("- ").append(timeFmt.format(n.getCreatedAt()))
                    .append(" [").append(n.getSentiment()).append("]: ")
                    .append(n.getContentText()).append("\n");
        }
        return sb.toString();
    }
}