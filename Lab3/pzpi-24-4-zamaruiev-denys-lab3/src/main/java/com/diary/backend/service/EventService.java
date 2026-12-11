package com.diary.backend.service;

import com.diary.backend.dto.request.BatchEventRequest;
import com.diary.backend.dto.request.EventFilter;
import com.diary.backend.dto.response.BatchSyncResponse;
import com.diary.backend.dto.response.EventResponse;
import com.diary.backend.entity.Device;
import com.diary.backend.entity.Event;
import com.diary.backend.entity.GestureMapping;
import com.diary.backend.entity.enums.EventStatus;
import com.diary.backend.exception.ResourceNotFoundException;
import com.diary.backend.repository.DeviceRepository;
import com.diary.backend.repository.EventRepository;
import com.diary.backend.repository.GestureMappingRepository;
import com.diary.backend.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {

    private final DeviceRepository deviceRepository;
    private final EventRepository eventRepository;
    private final GestureMappingRepository mappingRepository;
    private final ImuSignalAnalyzerService imuAnalyzer;

    @Transactional
    public BatchSyncResponse syncBatchEvents(BatchEventRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        Device device = deviceRepository.findByDeviceUidAndUserId(request.deviceUid(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("error.device.not_found"));

        int accepted = 0;
        int duplicates = 0;

        for (BatchEventRequest.SingleEventItem item : request.events()) {
            if (eventRepository.existsByDeviceIdAndOccurredAt(device.getId(), item.occurredAt())) {
                duplicates++;
                continue;
            }

            // Математичний аналіз телеметрії акселерометра (IMU)
            var analysis = imuAnalyzer.analyze(item.gestureType(), item.imuData());

            Map<String, Object> enrichedImu = new LinkedHashMap<>();
            if (item.imuData() != null) {
                enrichedImu.putAll(item.imuData());
            }
            enrichedImu.put("accelerationMagnitudeG", analysis.accelerationMagnitudeG());
            enrichedImu.put("confidenceScore", analysis.confidenceScore());
            enrichedImu.put("noiseSuspected", analysis.noiseSuspected());

            String suggestedTag = mappingRepository
                    .findByUserIdAndGestureTypeAndContextMode(userId, item.gestureType(), item.contextMode())
                    .map(GestureMapping::getDefaultTag)
                    .orElse(null);

            EventStatus initialStatus = analysis.noiseSuspected()
                    ? EventStatus.REJECTED
                    : EventStatus.PENDING;

            Event event = Event.builder()
                    .user(device.getUser())
                    .device(device)
                    .occurredAt(item.occurredAt())
                    .gestureType(item.gestureType())
                    .contextMode(item.contextMode())
                    .imuData(enrichedImu)
                    .suggestedTag(suggestedTag)
                    .status(initialStatus)
                    .createdAt(Instant.now())
                    .build();

            eventRepository.save(event);
            accepted++;
        }

        device.setLastSyncAt(Instant.now());
        deviceRepository.save(device);

        return new BatchSyncResponse(request.events().size(), accepted, duplicates);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getEvents(EventFilter filter) {
        UUID userId = SecurityUtils.getCurrentUserId();
        return eventRepository.findAllByUserIdOrderByOccurredAtDesc(userId).stream()
                .filter(e -> filter.status() == null || e.getStatus() == filter.status())
                .filter(e -> filter.gestureType() == null || e.getGestureType() == filter.gestureType())
                .filter(e -> filter.tag() == null || filter.tag().isBlank()
                        || filter.tag().equalsIgnoreCase(e.getConfirmedTag())
                        || filter.tag().equalsIgnoreCase(e.getSuggestedTag()))
                .map(EventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getPendingEvents() {
        UUID userId = SecurityUtils.getCurrentUserId();
        return eventRepository.findAllByUserIdAndStatusOrderByOccurredAtDesc(userId, EventStatus.PENDING).stream()
                .map(EventResponse::from)
                .toList();
    }

    @Transactional
    public EventResponse confirmEvent(UUID id, String customTag) {
        UUID userId = SecurityUtils.getCurrentUserId();
        Event event = eventRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("error.event.not_found"));

        String finalTag = (customTag != null && !customTag.isBlank())
                ? customTag.trim()
                : event.getSuggestedTag();

        event.setConfirmedTag(finalTag);
        event.setStatus(EventStatus.CONFIRMED);
        return EventResponse.from(eventRepository.save(event));
    }

    @Transactional
    public void rejectEvent(UUID id) {
        UUID userId = SecurityUtils.getCurrentUserId();
        Event event = eventRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("error.event.not_found"));

        event.setStatus(EventStatus.REJECTED);
        eventRepository.save(event);
    }

    @Transactional
    public void deleteEvent(UUID id) {
        UUID userId = SecurityUtils.getCurrentUserId();
        Event event = eventRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("error.event.not_found"));
        eventRepository.delete(event);
    }
}