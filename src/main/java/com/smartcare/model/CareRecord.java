package com.smartcare.model;

import java.time.LocalDateTime;

public record CareRecord(
        Long rid,
        Long uid,
        String did,
        Enums.CareMode mode,
        LocalDateTime startTime,
        LocalDateTime endTime,
        int duration,
        Enums.RecordStatus status
) {
}
