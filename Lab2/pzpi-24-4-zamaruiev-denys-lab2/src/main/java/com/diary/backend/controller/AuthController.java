package com.diary.backend.controller;

import com.diary.backend.dto.request.LoginRequest;
import com.diary.backend.dto.request.RegisterRequest;
import com.diary.backend.dto.response.AuthResponse;
import com.diary.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "1. Автентифікація", description = "Реєстрація користувачів та отримання JWT-токенів")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Реєстрація нового користувача",
            description = "Створює обліковий запис, налаштування приватності та профіль ШІ за замовчуванням")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Вхід у систему",
            description = "Перевіряє облікові дані та повертає JWT-токен доступу")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}