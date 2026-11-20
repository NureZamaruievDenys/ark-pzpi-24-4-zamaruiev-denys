package com.diary.backend.service;

import com.diary.backend.dto.request.BatchEventRequest;
import com.diary.backend.dto.request.EventFilter;
import com.diary.backend.dto.response.BatchSyncResponse;
import com.diary.backend.dto.response.EventResponse;
import com.diary.backend.entity.Device;
import com.diary.backend.entity.Event;
import com.diary.backend.entity.GestureMapping;
import com.diary.backend.entity.User;
import com.diary.backend.entity.enums.ContextMode;
import com.diary.backend.entity.enums.EventStatus;
import com.diary.backend.exception.BadRequestException;
import com.diary.backend.exception.ResourceNotFoundException;
import com.diary.backend.repository.DeviceRepository;
import com.diary.backend.repository.EventRepository;
import com.diary.backend.repository.GestureMappingRepository;
import com.diary.backend.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final DeviceRepository deviceRepository;
    private final GestureMappingRepository mappingRepository;
    private final UserProfileService userProfileService;

    @Transactional
    public BatchSyncResponse syncBatchEvents(BatchEventRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        Device device = deviceRepository.findByDeviceUid(request.deviceUid().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Пристрій із UID '" + request.deviceUid() + "' не знайдено"));

        if (!device.getUser().getId().equals(userId)) {
            throw new BadRequestException("Цей пристрій належить іншому користувачеві");
        }

        User user = device.getUser();
        Instant now = Instant.now();
        int savedCount = 0;
        int duplicatesSkipped = 0;

        for (BatchEventRequest.SingleEventItem item : request.events()) {
            if (eventRepository.existsByDeviceIdAndOccurredAt(device.getId(), item.occurredAt())) {
                duplicatesSkipped++;
                continue;
            }

            ContextMode mode = item.contextMode() != null ? item.contextMode() : ContextMode.DEFAULT;

            String suggestedTag = mappingRepository
                    .findByUserIdAndGestureTypeAndContextMode(userId, item.gestureType(), mode)
                    .map(GestureMapping::getDefaultTag)
                    .orElse(null);

            Event event = Event.builder()
                    .user(user)
                    .device(device)
                    .occurredAt(item.occurredAt())
                    .gestureType(item.gestureType())
                    .contextMode(mode)
                    .imuData(item.imuData())
                    .suggestedTag(suggestedTag)
                    .status(EventStatus.PENDING)
                    .createdAt(now)
                    .build();

            eventRepository.save(event);
            savedCount++;
        }

        device.setLastSyncAt(now);
        deviceRepository.save(device);

        return new BatchSyncResponse(request.events().size(), savedCount, duplicatesSkipped);
    }

    public List<EventResponse> getEvents(EventFilter filter) {
        User user = userProfileService.getCurrentUserEntity();
        UUID userId = user.getId();
        List<Event> events;

        if (filter != null && filter.date() != null) {
            ZoneId zoneId = resolveZoneId(user.getTimezone());
            Instant start = filter.date().atStartOfDay(zoneId).toInstant();
            Instant end = filter.date().plusDays(1).atStartOfDay(zoneId).toInstant();
            events = eventRepository.findAllByUserIdAndOccurredAtBetweenOrderByOccurredAtAsc(userId, start, end);
        } else {
            events = eventRepository.findAllByUserIdOrderByOccurredAtDesc(userId);
        }

        return events.stream()
                .filter(e -> filter == null || filter.status() == null || e.getStatus() == filter.status())
                .filter(e -> filter == null || filter.gestureType() == null || e.getGestureType() == filter.gestureType())
                .filter(e -> {
                    if (filter == null || filter.tag() == null || filter.tag().isBlank()) return true;
                    String target = filter.tag().trim().toLowerCase();
                    String confirmed = e.getConfirmedTag() != null ? e.getConfirmedTag().toLowerCase() : "";
                    String suggested = e.getSuggestedTag() != null ? e.getSuggestedTag().toLowerCase() : "";
                    return confirmed.contains(target) || suggested.contains(target);
                })
                .map(EventResponse::from)
                .toList();
    }

    public List<EventResponse> getPendingEvents() {
        UUID userId = SecurityUtils.getCurrentUserId();
        return eventRepository.findAllByUserIdAndStatusOrderByOccurredAtDesc(userId, EventStatus.PENDING)
                .stream()
                .map(EventResponse::from)
                .toList();
    }

    @Transactional
    public EventResponse confirmEvent(UUID eventId, String customTag) {
        UUID userId = SecurityUtils.getCurrentUserId();
        Event event = eventRepository.findByIdAndUserId(eventId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Подію не знайдено"));

        String finalTag;
        if (customTag != null && !customTag.isBlank()) {
            String trimmed = customTag.trim();
            finalTag = trimmed.startsWith("#") ? trimmed : "#" + trimmed;
        } else if (event.getSuggestedTag() != null && !event.getSuggestedTag().isBlank()) {
            finalTag = event.getSuggestedTag();
        } else {
            throw new BadRequestException("Для цієї події немає запропонованого тегу — передайте параметр tag");
        }

        event.setConfirmedTag(finalTag);
        event.setStatus(EventStatus.CONFIRMED);
        return EventResponse.from(eventRepository.save(event));
    }

    @Transactional
    public void rejectEvent(UUID eventId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        Event event = eventRepository.findByIdAndUserId(eventId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Подію не знайдено"));
        event.setStatus(EventStatus.REJECTED);
        eventRepository.save(event);
    }

    @Transactional
    public void deleteEvent(UUID eventId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        Event event = eventRepository.findByIdAndUserId(eventId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Подію не знайдено"));
        eventRepository.delete(event);
    }

    private ZoneId resolveZoneId(String timezone) {
        try {
            return ZoneId.of(timezone);
        } catch (Exception e) {
            return ZoneId.of("Europe/Kyiv");
        }
    }
}