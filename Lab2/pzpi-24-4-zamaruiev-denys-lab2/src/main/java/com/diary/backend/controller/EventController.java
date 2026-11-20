package com.diary.backend.controller;

import com.diary.backend.dto.request.BatchEventRequest;
import com.diary.backend.dto.request.EventFilter;
import com.diary.backend.dto.response.BatchSyncResponse;
import com.diary.backend.dto.response.EventResponse;
import com.diary.backend.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
@Tag(name = "5. Події та таймстампи", description = "Пакетне приймання міток із браслета, фільтрація та підтвердження тегів")
public class EventController {

    private final EventService eventService;

    @PostMapping("/batch")
    @Operation(summary = "Пакетна синхронізація подій із буфера браслета",
            description = "Приймає масив міток, відсіює дублікати та автоматично підставляє запропонований тег")
    public ResponseEntity<BatchSyncResponse> syncBatchEvents(@Valid @RequestBody BatchEventRequest request) {
        return ResponseEntity.ok(eventService.syncBatchEvents(request));
    }

    @GetMapping
    @Operation(summary = "Отримати стрічку подій із фільтрацією",
            description = "Дозволяє фільтрувати події за датою, тегом, статусом підтвердження або типом жесту")
    public ResponseEntity<List<EventResponse>> getEvents(@ParameterObject @ModelAttribute EventFilter filter) {
        return ResponseEntity.ok(eventService.getEvents(filter));
    }

    @GetMapping("/pending")
    @Operation(summary = "Отримати чергу непідтверджених подій (PENDING)")
    public ResponseEntity<List<EventResponse>> getPendingEvents() {
        return ResponseEntity.ok(eventService.getPendingEvents());
    }

    @PatchMapping("/{id}/confirm")
    @Operation(summary = "Підтвердити або змінити тег події",
            description = "Переводить подію у статус CONFIRMED. Якщо параметр tag не передано, використовується suggestedTag")
    public ResponseEntity<EventResponse> confirmEvent(
            @PathVariable UUID id,
            @Parameter(description = "Власний тег користувача (опціонально)")
            @RequestParam(required = false) String tag
    ) {
        return ResponseEntity.ok(eventService.confirmEvent(id, tag));
    }

    @PatchMapping("/{id}/reject")
    @Operation(summary = "Відхилити помилкову фіксацію жесту (статус REJECTED)")
    public ResponseEntity<Void> rejectEvent(@PathVariable UUID id) {
        eventService.rejectEvent(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити подію")
    public ResponseEntity<Void> deleteEvent(@PathVariable UUID id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }
}