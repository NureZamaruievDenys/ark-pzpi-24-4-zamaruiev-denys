package com.diary.backend.repository;

import com.diary.backend.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeviceRepository extends JpaRepository<Device, UUID> {
    List<Device> findAllByUserId(UUID userId);
    Optional<Device> findByDeviceUid(String deviceUid);
    Optional<Device> findByIdAndUserId(UUID id, UUID userId);
    Optional<Device> findByDeviceUidAndUserId(String deviceUid, UUID userId);
}