package com.smartcare.model;

import java.time.LocalDateTime;

public record User(
        Long uid,
        String username,
        String phone,
        String password,
        LocalDateTime createTime,
        LocalDateTime lastLogin,
        boolean admin
) {
}
