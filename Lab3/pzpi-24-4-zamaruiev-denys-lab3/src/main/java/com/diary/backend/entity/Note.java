package com.diary.backend.entity;

import com.diary.backend.entity.enums.NoteSource;
import com.diary.backend.entity.enums.Sentiment;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(name = "content_text", nullable = false, columnDefinition = "TEXT")
    private String contentText;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 32)
    private NoteSource sourceType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Sentiment sentiment;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}