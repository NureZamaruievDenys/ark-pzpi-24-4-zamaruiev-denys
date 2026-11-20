package com.diary.backend.service;

import com.diary.backend.dto.response.ReminderDraftResponse;
import com.diary.backend.entity.ReminderDraft;
import com.diary.backend.entity.enums.ReminderStatus;
import com.diary.backend.exception.BadRequestException;
import com.diary.backend.exception.ResourceNotFoundException;
import com.diary.backend.repository.ReminderDraftRepository;
import com.diary.backend.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReminderService {

    private final ReminderDraftRepository reminderRepository;

    public List<ReminderDraftResponse> getReminders(ReminderStatus status) {
        UUID userId = SecurityUtils.getCurrentUserId();
        List<ReminderDraft> list = (status != null)
                ? reminderRepository.findAllByUserIdAndStatusOrderBySuggestedTimeAsc(userId, status)
                : reminderRepository.findAllByUserIdOrderBySuggestedTimeAsc(userId);

        return list.stream().map(ReminderDraftResponse::from).toList();
    }

    @Transactional
    public ReminderDraftResponse updateStatus(UUID reminderId, ReminderStatus newStatus) {
        if (newStatus == ReminderStatus.DRAFT) {
            throw new BadRequestException("Неможливо повернути нагадування у статус DRAFT");
        }
        UUID userId = SecurityUtils.getCurrentUserId();
        ReminderDraft draft = reminderRepository.findByIdAndUserId(reminderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Чернетку нагадування не знайдено"));

        draft.setStatus(newStatus);
        return ReminderDraftResponse.from(reminderRepository.save(draft));
    }
}