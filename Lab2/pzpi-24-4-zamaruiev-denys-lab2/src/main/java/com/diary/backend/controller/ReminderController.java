package com.diary.backend.controller;

import com.diary.backend.dto.response.ReminderDraftResponse;
import com.diary.backend.entity.enums.ReminderStatus;
import com.diary.backend.service.ReminderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reminders")
@RequiredArgsConstructor
@Tag(name = "8. Нагадування", description = "Підтвердження або відхилення чернеток завдань, виділених ШІ")
public class ReminderController {

    private final ReminderService reminderService;

    @GetMapping
    @Operation(summary = "Отримати список нагадувань",
            description = "Дозволяє відфільтрувати чернетки за статусом (DRAFT, CONFIRMED, DISMISSED)")
    public ResponseEntity<List<ReminderDraftResponse>> getReminders(
            @RequestParam(required = false) ReminderStatus status
    ) {
        return ResponseEntity.ok(reminderService.getReminders(status));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Підтвердити або відхилити чернетку нагадування")
    public ResponseEntity<ReminderDraftResponse> updateReminderStatus(
            @PathVariable UUID id,
            @Parameter(description = "Новий статус: CONFIRMED або DISMISSED")
            @RequestParam ReminderStatus status
    ) {
        return ResponseEntity.ok(reminderService.updateStatus(id, status));
    }
}
