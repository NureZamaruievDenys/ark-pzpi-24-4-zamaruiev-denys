package com.diary.backend.dto.request;

import com.diary.backend.entity.enums.NoteSource;
import com.diary.backend.entity.enums.Sentiment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateNoteRequest(
        UUID eventId,

        @NotBlank(message = "Текст нотатки не може бути порожнім")
        String contentText,

        @NotNull(message = "Джерело нотатки (VOICE або TEXT) є обов'язковим")
        NoteSource sourceType,

        Sentiment sentiment
) {}