package com.diary.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_privacy_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPrivacySettings {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "llm_consent", nullable = false)
    private boolean llmConsent;

    @Column(name = "retention_days", nullable = false)
    private Integer retentionDays;

    @Column(name = "auto_delete_raw", nullable = false)
    private boolean autoDeleteRaw;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}