package com.diary.backend.repository;

import com.diary.backend.entity.GestureMapping;
import com.diary.backend.entity.enums.ContextMode;
import com.diary.backend.entity.enums.GestureType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GestureMappingRepository extends JpaRepository<GestureMapping, UUID> {
    List<GestureMapping> findAllByUserId(UUID userId);
    Optional<GestureMapping> findByUserIdAndGestureTypeAndContextMode(
            UUID userId, GestureType gestureType, ContextMode contextMode);
    Optional<GestureMapping> findByIdAndUserId(UUID id, UUID userId);
}