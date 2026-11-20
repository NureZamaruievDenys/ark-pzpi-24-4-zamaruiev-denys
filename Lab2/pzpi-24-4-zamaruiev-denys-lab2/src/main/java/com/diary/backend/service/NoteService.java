package com.diary.backend.service;

import com.diary.backend.dto.request.CreateNoteRequest;
import com.diary.backend.dto.response.NoteResponse;
import com.diary.backend.entity.Event;
import com.diary.backend.entity.Note;
import com.diary.backend.entity.User;
import com.diary.backend.entity.enums.Sentiment;
import com.diary.backend.exception.ResourceNotFoundException;
import com.diary.backend.repository.EventRepository;
import com.diary.backend.repository.NoteRepository;
import com.diary.backend.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;
    private final EventRepository eventRepository;
    private final UserProfileService userProfileService;

    @Transactional
    public NoteResponse createNote(CreateNoteRequest request) {
        User user = userProfileService.getCurrentUserEntity();
        Event linkedEvent = null;

        if (request.eventId() != null) {
            linkedEvent = eventRepository.findByIdAndUserId(request.eventId(), user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Прив'язану подію не знайдено"));
        }

        Sentiment sentiment = request.sentiment() != null
                ? request.sentiment()
                : detectBasicSentiment(request.contentText());

        Note note = Note.builder()
                .user(user)
                .event(linkedEvent)
                .contentText(request.contentText().trim())
                .sourceType(request.sourceType())
                .sentiment(sentiment)
                .createdAt(Instant.now())
                .build();

        return NoteResponse.from(noteRepository.save(note));
    }

    public List<NoteResponse> getNotes(LocalDate date, String query) {
        User user = userProfileService.getCurrentUserEntity();
        UUID userId = user.getId();
        List<Note> notes;

        if (query != null && !query.isBlank()) {
            notes = noteRepository.findAllByUserIdAndContentTextContainingIgnoreCaseOrderByCreatedAtDesc(
                    userId, query.trim());
        } else if (date != null) {
            ZoneId zoneId = ZoneId.of(user.getTimezone());
            Instant start = date.atStartOfDay(zoneId).toInstant();
            Instant end = date.plusDays(1).atStartOfDay(zoneId).toInstant();
            notes = noteRepository.findAllByUserIdAndCreatedAtBetweenOrderByCreatedAtAsc(userId, start, end);
        } else {
            notes = noteRepository.findAllByUserIdOrderByCreatedAtDesc(userId);
        }

        return notes.stream().map(NoteResponse::from).toList();
    }

    @Transactional
    public void deleteNote(UUID noteId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        Note note = noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Нотатку не знайдено"));
        noteRepository.delete(note);
    }

    private Sentiment detectBasicSentiment(String text) {
        String lower = text.toLowerCase();
        if (lower.contains("стрес") || lower.contains("дедлайн") || lower.contains("нерв") || lower.contains("втом")) {
            return Sentiment.STRESS;
        }
        if (lower.contains("чудов") || lower.contains("раді") || lower.contains("успіх") || lower.contains("клас")) {
            return Sentiment.POSITIVE;
        }
        if (lower.contains("поган") || lower.contains("сумно") || lower.contains("проблем")) {
            return Sentiment.NEGATIVE;
        }
        return Sentiment.NEUTRAL;
    }
}