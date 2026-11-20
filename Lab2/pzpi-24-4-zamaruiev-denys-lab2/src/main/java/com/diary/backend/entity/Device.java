package com.diary.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "devices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "device_uid", nullable = false, unique = true, length = 128)
    private String deviceUid;

    @Column(name = "device_name", nullable = false, length = 128)
    private String deviceName;

    @Column(name = "firmware_version", length = 32)
    private String firmwareVersion;

    @Column(name = "last_sync_at")
    private Instant lastSyncAt;
}