package com.diary.backend.dto.response;

import com.diary.backend.entity.Device;

import java.time.Instant;
import java.util.UUID;

public record DeviceResponse(
        UUID id,
        String deviceUid,
        String deviceName,
        String firmwareVersion,
        Instant lastSyncAt
) {
    public static DeviceResponse from(Device device) {
        return new DeviceResponse(
                device.getId(),
                device.getDeviceUid(),
                device.getDeviceName(),
                device.getFirmwareVersion(),
                device.getLastSyncAt()
        );
    }
}