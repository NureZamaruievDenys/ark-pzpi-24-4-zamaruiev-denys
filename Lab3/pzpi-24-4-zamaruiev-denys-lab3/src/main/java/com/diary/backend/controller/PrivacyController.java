package com.diary.backend.controller;

import com.diary.backend.dto.request.PrivacySettingsRequest;
import com.diary.backend.dto.response.FullUserExportResponse;
import com.diary.backend.dto.response.PrivacySettingsResponse;
import com.diary.backend.service.PrivacyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/privacy")
@RequiredArgsConstructor
@Tag(name = "9. Приватність та GDPR", description = "Керування згодою на ШІ, термінами зберігання, експортом та видаленням даних")
public class PrivacyController {

    private final PrivacyService privacyService;

    @GetMapping("/settings")
    @Operation(summary = "Отримати поточні налаштування приватності")
    public ResponseEntity<PrivacySettingsResponse> getSettings() {
        return ResponseEntity.ok(privacyService.getSettings());
    }

    @PutMapping("/settings")
    @Operation(summary = "Оновити політику приватності",
            description = "Встановлює дозвіл на передачу даних у ШІ (llmConsent), термін зберігання (retentionDays) та автовидалення")
    public ResponseEntity<PrivacySettingsResponse> updateSettings(@Valid @RequestBody PrivacySettingsRequest request) {
        return ResponseEntity.ok(privacyService.updateSettings(request));
    }

    @GetMapping("/export")
    @Operation(summary = "Повний експорт архіву користувача",
            description = "Повертає всі дані користувача (профіль, пристрої, події, нотатки, зведення) у єдиному JSON")
    public ResponseEntity<FullUserExportResponse> exportAllUserData() {
        return ResponseEntity.ok(privacyService.exportAllUserData());
    }

    @DeleteMapping("/purge")
    @Operation(summary = "Безповоротне видалення облікового запису та всіх даних",
            description = "Реалізація права на забуття (GDPR): каскадно видаляє всі записи користувача з БД")
    public ResponseEntity<Void> purgeAccount() {
        privacyService.purgeCurrentUserAccount();
        return ResponseEntity.noContent().build();
    }
}