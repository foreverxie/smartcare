package com.smartcare.model;

import java.time.LocalDateTime;

public record Device(
        String did,
        Long uid,
        String deviceName,
        Enums.DeviceStatus status,
        int remainingSeconds,
        LocalDateTime bindTime
) {
}
