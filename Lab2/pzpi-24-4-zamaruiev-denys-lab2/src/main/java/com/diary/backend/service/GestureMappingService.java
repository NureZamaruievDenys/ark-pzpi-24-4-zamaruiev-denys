package com.diary.backend.service;

import com.diary.backend.dto.request.GestureMappingRequest;
import com.diary.backend.dto.response.GestureMappingResponse;
import com.diary.backend.entity.GestureMapping;
import com.diary.backend.entity.User;
import com.diary.backend.exception.ResourceNotFoundException;
import com.diary.backend.repository.GestureMappingRepository;
import com.diary.backend.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GestureMappingService {

    private final GestureMappingRepository mappingRepository;
    private final UserProfileService userProfileService;

    public List<GestureMappingResponse> getUserMappings() {
        UUID userId = SecurityUtils.getCurrentUserId();
        return mappingRepository.findAllByUserId(userId)
                .stream()
                .map(GestureMappingResponse::from)
                .toList();
    }

    @Transactional
    public GestureMappingResponse upsertMapping(GestureMappingRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        String normalizedTag = normalizeTag(request.defaultTag());

        GestureMapping mapping = mappingRepository
                .findByUserIdAndGestureTypeAndContextMode(userId, request.gestureType(), request.contextMode())
                .orElseGet(() -> {
                    User user = userProfileService.getCurrentUserEntity();
                    return GestureMapping.builder()
                            .user(user)
                            .gestureType(request.gestureType())
                            .contextMode(request.contextMode())
                            .build();
                });

        mapping.setDefaultTag(normalizedTag);
        return GestureMappingResponse.from(mappingRepository.save(mapping));
    }

    @Transactional
    public void deleteMapping(UUID mappingId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        GestureMapping mapping = mappingRepository.findByIdAndUserId(mappingId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Правило прив'язки жесту не знайдено"));
        mappingRepository.delete(mapping);
    }

    private String normalizeTag(String tag) {
        String trimmed = tag.trim();
        return trimmed.startsWith("#") ? trimmed : "#" + trimmed;
    }
}