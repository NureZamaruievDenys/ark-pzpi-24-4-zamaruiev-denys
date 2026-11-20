package com.diary.backend.repository;

import com.diary.backend.entity.Event;
import com.diary.backend.entity.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {

    boolean existsByDeviceIdAndOccurredAt(UUID deviceId, Instant occurredAt);

    List<Event> findAllByUserIdOrderByOccurredAtDesc(UUID userId);

    List<Event> findAllByUserIdAndOccurredAtBetweenOrderByOccurredAtAsc(
            UUID userId, Instant start, Instant end);

    List<Event> findAllByUserIdAndStatusOrderByOccurredAtDesc(UUID userId, EventStatus status);

    List<Event> findAllByUserIdAndStatusAndOccurredAtBetweenOrderByOccurredAtAsc(
            UUID userId, EventStatus status, Instant start, Instant end);

    Optional<Event> findByIdAndUserId(UUID id, UUID userId);

    @Modifying
    @Query("DELETE FROM Event e WHERE e.user.id = :userId AND e.occurredAt < :cutoff")
    int deleteOlderThan(@Param("userId") UUID userId, @Param("cutoff") Instant cutoff);
}