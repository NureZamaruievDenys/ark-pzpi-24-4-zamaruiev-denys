package com.diary.backend.entity;

import com.diary.backend.entity.enums.ContextMode;
import com.diary.backend.entity.enums.GestureType;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "gesture_mappings", uniqueConstraints = {
        @UniqueConstraint(name = "uq_user_gesture_context", columnNames = {"user_id", "gesture_type", "context_mode"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GestureMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "gesture_type", nullable = false, length = 32)
    private GestureType gestureType;

    @Enumerated(EnumType.STRING)
    @Column(name = "context_mode", nullable = false, length = 32)
    private ContextMode contextMode;

    @Column(name = "default_tag", nullable = false, length = 64)
    private String defaultTag;
}