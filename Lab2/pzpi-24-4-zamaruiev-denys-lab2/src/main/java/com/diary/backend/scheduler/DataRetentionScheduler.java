package com.diary.backend.scheduler;

import com.diary.backend.entity.UserPrivacySettings;
import com.diary.backend.repository.EventRepository;
import com.diary.backend.repository.UserPrivacySettingsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataRetentionScheduler {

    private final UserPrivacySettingsRepository privacySettingsRepository;
    private final EventRepository eventRepository;

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void purgeExpiredRawEvents() {
        List<UserPrivacySettings> settingsList = privacySettingsRepository.findAllByAutoDeleteRawTrue();
        Instant now = Instant.now();

        for (UserPrivacySettings settings : settingsList) {
            Instant cutoff = now.minus(settings.getRetentionDays(), ChronoUnit.DAYS);
            int deleted = eventRepository.deleteOlderThan(settings.getUserId(), cutoff);
            if (deleted > 0) {
                log.info("Автоочищення: видалено {} застарілих подій для користувача {}",
                        deleted, settings.getUserId());
            }
        }
    }
}