package com.diary.backend.dto.response;

import java.time.Instant;
import java.util.List;

public record FullUserExportResponse(
        Instant exportedAt,
        UserProfileResponse profile,
        PrivacySettingsResponse privacySettings,
        LlmProfileResponse llmProfile,
        List<DeviceResponse> devices,
        List<GestureMappingResponse> gestureMappings,
        List<EventResponse> events,
        List<NoteResponse> notes,
        List<DailySummaryResponse> dailySummaries
) {}