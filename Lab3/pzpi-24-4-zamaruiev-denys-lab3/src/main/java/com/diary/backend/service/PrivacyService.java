package com.diary.backend.service;

import com.diary.backend.dto.request.PrivacySettingsRequest;
import com.diary.backend.dto.response.*;
import com.diary.backend.entity.DailySummary;
import com.diary.backend.entity.User;
import com.diary.backend.entity.UserLlmProfile;
import com.diary.backend.entity.UserPrivacySettings;
import com.diary.backend.exception.ResourceNotFoundException;
import com.diary.backend.repository.*;
import com.diary.backend.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PrivacyService {

    private final UserRepository userRepository;
    private final UserPrivacySettingsRepository privacySettingsRepository;
    private final UserLlmProfileRepository llmProfileRepository;
    private final DeviceRepository deviceRepository;
    private final GestureMappingRepository mappingRepository;
    private final EventRepository eventRepository;
    private final NoteRepository noteRepository;
    private final DailySummaryRepository summaryRepository;
    private final ReminderDraftRepository reminderRepository;
    private final UserProfileService userProfileService;

    public PrivacySettingsResponse getSettings() {
        UUID userId = SecurityUtils.getCurrentUserId();
        UserPrivacySettings settings = privacySettingsRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Налаштування приватності не знайдено"));
        return PrivacySettingsResponse.from(settings);
    }

    @Transactional
    public PrivacySettingsResponse updateSettings(PrivacySettingsRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        UserPrivacySettings settings = privacySettingsRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Налаштування приватності не знайдено"));

        settings.setLlmConsent(request.llmConsent());
        settings.setRetentionDays(request.retentionDays());
        settings.setAutoDeleteRaw(request.autoDeleteRaw());
        settings.setUpdatedAt(Instant.now());

        return PrivacySettingsResponse.from(privacySettingsRepository.save(settings));
    }

    @Transactional(readOnly = true)
    public FullUserExportResponse exportAllUserData() {
        User user = userProfileService.getCurrentUserEntity();
        UUID userId = user.getId();

        UserPrivacySettings privacy = privacySettingsRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Налаштування приватності не знайдено"));
        UserLlmProfile llmProfile = llmProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Профіль ШІ не знайдено"));

        List<DeviceResponse> devices = deviceRepository.findAllByUserId(userId)
                .stream().map(DeviceResponse::from).toList();
        List<GestureMappingResponse> mappings = mappingRepository.findAllByUserId(userId)
                .stream().map(GestureMappingResponse::from).toList();
        List<EventResponse> events = eventRepository.findAllByUserIdOrderByOccurredAtDesc(userId)
                .stream().map(EventResponse::from).toList();
        List<NoteResponse> notes = noteRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(NoteResponse::from).toList();

        List<DailySummaryResponse> summaries = summaryRepository.findAllByUserIdOrderBySummaryDateDesc(userId)
                .stream()
                .map((DailySummary s) -> DailySummaryResponse.from(s, reminderRepository.findAllBySummaryId(s.getId())))
                .toList();

        return new FullUserExportResponse(
                Instant.now(),
                UserProfileResponse.from(user),
                PrivacySettingsResponse.from(privacy),
                LlmProfileResponse.from(llmProfile),
                devices,
                mappings,
                events,
                notes,
                summaries
        );
    }

    @Transactional
    public void purgeCurrentUserAccount() {
        User user = userProfileService.getCurrentUserEntity();
        userRepository.delete(user);
    }
}