package com.diary.backend.service;

import com.diary.backend.dto.request.DeviceRegisterRequest;
import com.diary.backend.dto.response.DeviceResponse;
import com.diary.backend.entity.Device;
import com.diary.backend.entity.User;
import com.diary.backend.exception.BadRequestException;
import com.diary.backend.exception.ResourceNotFoundException;
import com.diary.backend.repository.DeviceRepository;
import com.diary.backend.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final UserProfileService userProfileService;

    @Transactional
    public DeviceResponse registerDevice(DeviceRegisterRequest request) {
        if (deviceRepository.findByDeviceUid(request.deviceUid().trim()).isPresent()) {
            throw new BadRequestException("Пристрій із таким UID вже прив'язано до облікового запису");
        }

        User user = userProfileService.getCurrentUserEntity();
        Device device = Device.builder()
                .user(user)
                .deviceUid(request.deviceUid().trim())
                .deviceName(request.deviceName().trim())
                .firmwareVersion(request.firmwareVersion())
                .build();

        return DeviceResponse.from(deviceRepository.save(device));
    }

    public List<DeviceResponse> getUserDevices() {
        UUID userId = SecurityUtils.getCurrentUserId();
        return deviceRepository.findAllByUserId(userId)
                .stream()
                .map(DeviceResponse::from)
                .toList();
    }

    @Transactional
    public void removeDevice(UUID deviceId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        Device device = deviceRepository.findByIdAndUserId(deviceId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пристрій не знайдено"));
        deviceRepository.delete(device);
    }
}