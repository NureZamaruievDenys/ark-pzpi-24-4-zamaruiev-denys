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

@Slf4j
@Component
@RequiredArgsConstructor
public class DataRetentionScheduler {

    private final UserPrivacySettingsRepository privacyRepository;
    private final EventRepository eventRepository;

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public int purgeExpiredRawEvents() {
        List<UserPrivacySettings> policies = privacyRepository.findAllByAutoDeleteRawTrue();
        int totalDeleted = 0;
        for (UserPrivacySettings policy : policies) {
            Instant cutoff = Instant.now().minus(policy.getRetentionDays(), ChronoUnit.DAYS);
            int removed = eventRepository.deleteOlderThan(policy.getUserId(), cutoff);
            totalDeleted += removed;
        }
        log.info("DataRetentionScheduler purged {} expired raw events", totalDeleted);
        return totalDeleted;
    }
}