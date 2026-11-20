package com.diary.backend.controller;

import com.diary.backend.dto.response.AdminStatsResponse;
import com.diary.backend.dto.response.UserProfileResponse;
import com.diary.backend.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "10. Адміністрування", description = "Системна статистика та керування обліковими записами (лише для ROLE_ADMIN)")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    @Operation(summary = "Отримати зведену статистику системи")
    public ResponseEntity<AdminStatsResponse> getSystemStats() {
        return ResponseEntity.ok(adminService.getSystemStats());
    }

    @GetMapping("/users")
    @Operation(summary = "Отримати список усіх зареєстрованих користувачів")
    public ResponseEntity<List<UserProfileResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PatchMapping("/users/{id}/status")
    @Operation(summary = "Заблокувати або розблокувати користувача")
    public ResponseEntity<UserProfileResponse> updateUserStatus(
            @PathVariable UUID id,
            @RequestParam boolean active
    ) {
        return ResponseEntity.ok(adminService.updateUserStatus(id, active));
    }
}