package com.diary.backend.repository;

import com.diary.backend.entity.ReminderDraft;
import com.diary.backend.entity.enums.ReminderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReminderDraftRepository extends JpaRepository<ReminderDraft, UUID> {
    List<ReminderDraft> findAllBySummaryId(UUID summaryId);
    List<ReminderDraft> findAllByUserIdOrderBySuggestedTimeAsc(UUID userId);
    List<ReminderDraft> findAllByUserIdAndStatusOrderBySuggestedTimeAsc(UUID userId, ReminderStatus status);
    Optional<ReminderDraft> findByIdAndUserId(UUID id, UUID userId);
}