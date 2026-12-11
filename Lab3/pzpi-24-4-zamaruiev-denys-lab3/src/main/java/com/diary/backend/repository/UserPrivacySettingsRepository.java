package com.diary.backend.repository;

import com.diary.backend.entity.UserPrivacySettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserPrivacySettingsRepository extends JpaRepository<UserPrivacySettings, UUID> {
    List<UserPrivacySettings> findAllByAutoDeleteRawTrue();
}