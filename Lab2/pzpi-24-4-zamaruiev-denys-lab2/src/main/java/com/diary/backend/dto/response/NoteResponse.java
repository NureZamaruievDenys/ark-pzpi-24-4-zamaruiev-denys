package com.diary.backend.dto.response;

import com.diary.backend.entity.Note;
import com.diary.backend.entity.enums.NoteSource;
import com.diary.backend.entity.enums.Sentiment;

import java.time.Instant;
import java.util.UUID;

public record NoteResponse(
        UUID id,
        UUID eventId,
        String contentText,
        NoteSource sourceType,
        Sentiment sentiment,
        Instant createdAt
) {
    public static NoteResponse from(Note note) {
        return new NoteResponse(
                note.getId(),
                note.getEvent() != null ? note.getEvent().getId() : null,
                note.getContentText(),
                note.getSourceType(),
                note.getSentiment(),
                note.getCreatedAt()
        );
    }
}