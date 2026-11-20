package com.diary.backend.service;

import com.diary.backend.dto.request.LlmInstructionRequest;
import com.diary.backend.dto.request.UpdateProfileRequest;
import com.diary.backend.dto.response.LlmProfileResponse;
import com.diary.backend.dto.response.UserProfileResponse;
import com.diary.backend.entity.User;
import com.diary.backend.entity.UserLlmProfile;
import com.diary.backend.exception.BadRequestException;
import com.diary.backend.exception.ResourceNotFoundException;
import com.diary.backend.repository.UserLlmProfileRepository;
import com.diary.backend.repository.UserRepository;
import com.diary.backend.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserRepository userRepository;
    private final UserLlmProfileRepository llmProfileRepository;

    public UserProfileResponse getCurrentProfile() {
        User user = getCurrentUserEntity();
        return UserProfileResponse.from(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(UpdateProfileRequest request) {
        try {
            ZoneId.of(request.timezone());
        } catch (Exception e) {
            throw new BadRequestException("Некоректний ідентифікатор часового поясу: " + request.timezone());
        }

        User user = getCurrentUserEntity();
        user.setFullName(request.fullName().trim());
        user.setTimezone(request.timezone());
        user.setLocale(request.locale().trim());

        return UserProfileResponse.from(userRepository.save(user));
    }

    public LlmProfileResponse getLlmProfile() {
        UUID userId = SecurityUtils.getCurrentUserId();
        UserLlmProfile profile = llmProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Профіль налаштувань ШІ не знайдено"));
        return LlmProfileResponse.from(profile);
    }

    @Transactional
    public LlmProfileResponse updateLlmProfile(LlmInstructionRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        UserLlmProfile profile = llmProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Профіль налаштувань ШІ не знайдено"));

        profile.setCustomInstruction(request.customInstruction());
        profile.setSummaryTime(request.summaryTime());

        return LlmProfileResponse.from(llmProfileRepository.save(profile));
    }

    public User getCurrentUserEntity() {
        UUID userId = SecurityUtils.getCurrentUserId();
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Користувача не знайдено"));
    }
}