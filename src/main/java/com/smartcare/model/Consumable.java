package com.smartcare.model;

import java.time.LocalDateTime;

public record Consumable(
        String cid,
        String did,
        int filterLife,
        int fragranceLevel,
        LocalDateTime lastUpdate
) {
}
