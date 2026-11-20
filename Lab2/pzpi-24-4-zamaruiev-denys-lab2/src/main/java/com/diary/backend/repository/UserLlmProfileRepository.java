package com.diary.backend.repository;

import com.diary.backend.entity.UserLlmProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserLlmProfileRepository extends JpaRepository<UserLlmProfile, UUID> {
}