package com.diary.backend.controller;

import com.diary.backend.dto.request.DeviceRegisterRequest;
import com.diary.backend.dto.response.DeviceResponse;
import com.diary.backend.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
@Tag(name = "3. Пристрої (IoT-браслети)", description = "Реєстрація та керування прив'язаними браслетами")
public class DeviceController {

    private final DeviceService deviceService;

    @PostMapping
    @Operation(summary = "Прив'язати новий браслет",
            description = "Реєструє пристрій за його унікальним апаратним ідентифікатором (deviceUid)")
    public ResponseEntity<DeviceResponse> registerDevice(@Valid @RequestBody DeviceRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deviceService.registerDevice(request));
    }

    @GetMapping
    @Operation(summary = "Отримати список прив'язаних браслетів")
    public ResponseEntity<List<DeviceResponse>> getUserDevices() {
        return ResponseEntity.ok(deviceService.getUserDevices());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Відв'язати браслет від облікового запису")
    public ResponseEntity<Void> removeDevice(@PathVariable UUID id) {
        deviceService.removeDevice(id);
        return ResponseEntity.noContent().build();
    }
}