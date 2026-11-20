package com.diary.backend.controller;

import com.diary.backend.dto.request.LlmInstructionRequest;
import com.diary.backend.dto.request.UpdateProfileRequest;
import com.diary.backend.dto.response.LlmProfileResponse;
import com.diary.backend.dto.response.UserProfileResponse;
import com.diary.backend.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "2. Профіль та налаштування ШІ", description = "Керування профілем користувача, часовим поясом та інструкціями для LLM")
public class UserProfileController {

    private final UserProfileService userProfileService;

    @GetMapping("/me")
    @Operation(summary = "Отримати поточний профіль користувача")
    public ResponseEntity<UserProfileResponse> getCurrentProfile() {
        return ResponseEntity.ok(userProfileService.getCurrentProfile());
    }

    @PutMapping("/me")
    @Operation(summary = "Оновити дані профілю",
            description = "Змінює ім'я, часовий пояс (наприклад, Europe/Kyiv) або мову локалізації")
    public ResponseEntity<UserProfileResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userProfileService.updateProfile(request));
    }

    @GetMapping("/me/llm-profile")
    @Operation(summary = "Отримати персональні правила для ШІ-асистента")
    public ResponseEntity<LlmProfileResponse> getLlmProfile() {
        return ResponseEntity.ok(userProfileService.getLlmProfile());
    }

    @PutMapping("/me/llm-profile")
    @Operation(summary = "Оновити інструкцію та час вечірнього зведення для ШІ")
    public ResponseEntity<LlmProfileResponse> updateLlmProfile(@Valid @RequestBody LlmInstructionRequest request) {
        return ResponseEntity.ok(userProfileService.updateLlmProfile(request));
    }
}