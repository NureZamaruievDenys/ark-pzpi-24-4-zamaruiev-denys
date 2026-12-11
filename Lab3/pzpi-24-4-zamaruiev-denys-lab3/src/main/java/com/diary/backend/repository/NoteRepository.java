package com.diary.backend.repository;

import com.diary.backend.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NoteRepository extends JpaRepository<Note, UUID> {
    List<Note> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
    List<Note> findAllByUserIdAndCreatedAtBetweenOrderByCreatedAtAsc(
            UUID userId, Instant start, Instant end);
    List<Note> findAllByUserIdAndContentTextContainingIgnoreCaseOrderByCreatedAtDesc(
            UUID userId, String query);
    Optional<Note> findByIdAndUserId(UUID id, UUID userId);
}