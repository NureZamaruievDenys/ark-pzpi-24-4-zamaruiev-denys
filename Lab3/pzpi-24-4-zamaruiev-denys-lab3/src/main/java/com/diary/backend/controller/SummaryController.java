package com.diary.backend.controller;

import com.diary.backend.dto.response.DailySummaryResponse;
import com.diary.backend.service.SummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/summaries")
@RequiredArgsConstructor
@Tag(name = "7. ШІ-зведення дня", description = "Генерація та перегляд щоденних підсумків на основі підтверджених подій")
public class SummaryController {

    private final SummaryService summaryService;

    @PostMapping("/generate")
    @Operation(summary = "Згенерувати зведення за обрану дату",
            description = "Перевіряє згоду llmConsent, передає підтверджені події та нотатки в LLM і формує чернетки нагадувань")
    public ResponseEntity<DailySummaryResponse> generateSummary(
            @Parameter(description = "Дата зведення (YYYY-MM-DD)", example = "2026-11-20")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(summaryService.generateDailySummary(date));
    }

    @GetMapping("/{date}")
    @Operation(summary = "Отримати готове зведення за дату")
    public ResponseEntity<DailySummaryResponse> getSummaryByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(summaryService.getSummaryByDate(date));
    }
}