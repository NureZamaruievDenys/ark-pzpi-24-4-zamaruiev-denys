package com.diary.backend.entity;

import com.diary.backend.entity.enums.ContextMode;
import com.diary.backend.entity.enums.EventStatus;
import com.diary.backend.entity.enums.GestureType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "events", uniqueConstraints = {
        @UniqueConstraint(name = "uq_device_occurred_at", columnNames = {"device_id", "occurred_at"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "gesture_type", nullable = false, length = 32)
    private GestureType gestureType;

    @Enumerated(EnumType.STRING)
    @Column(name = "context_mode", nullable = false, length = 32)
    private ContextMode contextMode;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "imu_data", columnDefinition = "jsonb")
    private Map<String, Object> imuData;

    @Column(name = "suggested_tag", length = 64)
    private String suggestedTag;

    @Column(name = "confirmed_tag", length = 64)
    private String confirmedTag;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private EventStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}