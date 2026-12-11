package com.diary.backend.service;

import com.diary.backend.dto.response.AdminStatsResponse;
import com.diary.backend.dto.response.SecurityAuditResponse;
import com.diary.backend.dto.response.SystemBackupResponse;
import com.diary.backend.dto.response.UserProfileResponse;
import com.diary.backend.entity.User;
import com.diary.backend.entity.enums.EventStatus;
import com.diary.backend.entity.enums.Role;
import com.diary.backend.exception.BadRequestException;
import com.diary.backend.exception.ResourceNotFoundException;
import com.diary.backend.repository.*;
import com.diary.backend.scheduler.DataRetentionScheduler;
import com.diary.backend.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final DeviceRepository deviceRepository;
    private final EventRepository eventRepository;
    private final NoteRepository noteRepository;
    private final DailySummaryRepository summaryRepository;
    private final GestureMappingRepository gestureMappingRepository;
    private final UserPrivacySettingsRepository privacySettingsRepository;
    private final DataRetentionScheduler retentionScheduler;

    @Value("${app.jwt.expiration-ms:86400000}")
    private long jwtExpirationMs;

    @Transactional(readOnly = true)
    public AdminStatsResponse getSystemStats() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByActiveTrue();
        long totalEvents = eventRepository.count();
        long confirmedEvents = eventRepository.countByStatus(EventStatus.CONFIRMED);
        long pendingEvents = eventRepository.countByStatus(EventStatus.PENDING);

        double confirmationRate = totalEvents == 0
                ? 0.0
                : Math.round(((double) confirmedEvents / totalEvents) * 1000.0) / 10.0;

        return new AdminStatsResponse(
                totalUsers,
                activeUsers,
                deviceRepository.count(),
                totalEvents,
                confirmedEvents,
                pendingEvents,
                noteRepository.count(),
                summaryRepository.count(),
                confirmationRate,
                Instant.now()
        );
    }

    @Transactional(readOnly = true)
    public List<UserProfileResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserProfileResponse::from)
                .toList();
    }

    @Transactional
    public UserProfileResponse updateUserStatus(UUID targetUserId, boolean isActive) {
        if (targetUserId.equals(SecurityUtils.getCurrentUserId()) && !isActive) {
            throw new BadRequestException("error.admin.self_block");
        }
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("error.user.not_found"));
        user.setActive(isActive);
        return UserProfileResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserProfileResponse updateUserRole(UUID targetUserId, Role newRole) {
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("error.user.not_found"));
        user.setRole(newRole);
        return UserProfileResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public SystemBackupResponse exportConfigurationBackup() {
        List<SystemBackupResponse.MappingSnapshot> mappingsSnapshot = gestureMappingRepository.findAll().stream()
                .map(m -> new SystemBackupResponse.MappingSnapshot(
                        m.getId(),
                        m.getUser().getId(),
                        m.getGestureType(),
                        m.getContextMode(),
                        m.getDefaultTag()
                ))
                .toList();

        return new SystemBackupResponse(
                "1.1.0",
                Instant.now(),
                userRepository.count(),
                deviceRepository.count(),
                mappingsSnapshot.size(),
                mappingsSnapshot
        );
    }

    @Transactional
    public int triggerManualRetentionCleanup() {
        return retentionScheduler.purgeExpiredRawEvents();
    }

    @Transactional(readOnly = true)
    public SecurityAuditResponse getSecurityAuditStatus() {
        long consentedUsers = privacySettingsRepository.findAll().stream()
                .filter(s -> s.isLlmConsent())
                .count();

        return new SecurityAuditResponse(
                "HMAC-SHA256 (HS256)",
                jwtExpirationMs / 1000,
                true,
                true,
                consentedUsers,
                Instant.now()
        );
    }
}