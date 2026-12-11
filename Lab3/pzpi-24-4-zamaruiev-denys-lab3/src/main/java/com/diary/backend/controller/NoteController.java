package com.diary.backend.controller;

import com.diary.backend.dto.request.CreateNoteRequest;
import com.diary.backend.dto.response.NoteResponse;
import com.diary.backend.service.NoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notes")
@RequiredArgsConstructor
@Tag(name = "6. Нотатки", description = "Збереження текстових та розпізнаних голосових нотаток")
public class NoteController {

    private final NoteService noteService;

    @PostMapping
    @Operation(summary = "Створити нотатку",
            description = "Зберігає текст нотатки з опціональною прив'язкою до події браслета та автоматичним аналізом тональності")
    public ResponseEntity<NoteResponse> createNote(@Valid @RequestBody CreateNoteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(noteService.createNote(request));
    }

    @GetMapping
    @Operation(summary = "Отримати список нотаток за датою або пошуковим запитом")
    public ResponseEntity<List<NoteResponse>> getNotes(
            @Parameter(description = "Дата у форматі YYYY-MM-DD")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "Пошук за ключовим словом у тексті нотатки")
            @RequestParam(required = false) String query
    ) {
        return ResponseEntity.ok(noteService.getNotes(date, query));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити нотатку")
    public ResponseEntity<Void> deleteNote(@PathVariable UUID id) {
        noteService.deleteNote(id);
        return ResponseEntity.noContent().build();
    }
}