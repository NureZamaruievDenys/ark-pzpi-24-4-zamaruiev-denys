package com.diary.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record DeviceRegisterRequest(
        @NotBlank(message = "UID пристрою обов'язковий")
        String deviceUid,

        @NotBlank(message = "Назва пристрою обов'язкова")
        String deviceName,

        String firmwareVersion
) {}