package com.diary.backend.controller;

import com.diary.backend.dto.request.GestureMappingRequest;
import com.diary.backend.dto.response.GestureMappingResponse;
import com.diary.backend.service.GestureMappingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/mappings")
@RequiredArgsConstructor
@Tag(name = "4. Мапінг жестів", description = "Прив'язка фізичних жестів браслета та контекстних режимів до тегів")
public class GestureMappingController {

    private final GestureMappingService mappingService;

    @GetMapping
    @Operation(summary = "Отримати всі налаштовані правила жестів")
    public ResponseEntity<List<GestureMappingResponse>> getUserMappings() {
        return ResponseEntity.ok(mappingService.getUserMappings());
    }

    @PostMapping
    @Operation(summary = "Створити або оновити правило жесту",
            description = "Прив'язує комбінацію (gestureType + contextMode) до тегу за замовчуванням")
    public ResponseEntity<GestureMappingResponse> upsertMapping(@Valid @RequestBody GestureMappingRequest request) {
        return ResponseEntity.ok(mappingService.upsertMapping(request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити правило мапінгу")
    public ResponseEntity<Void> deleteMapping(@PathVariable UUID id) {
        mappingService.deleteMapping(id);
        return ResponseEntity.noContent().build();
    }
}