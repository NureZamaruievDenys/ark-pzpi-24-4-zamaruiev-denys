package com.diary.backend.repository;

import com.diary.backend.entity.DailySummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DailySummaryRepository extends JpaRepository<DailySummary, UUID> {
    Optional<DailySummary> findByUserIdAndSummaryDate(UUID userId, LocalDate summaryDate);
    List<DailySummary> findAllByUserIdOrderBySummaryDateDesc(UUID userId);
}