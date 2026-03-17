package com.smartcare.service;

import com.smartcare.model.CareRecord;
import com.smartcare.model.Consumable;
import com.smartcare.model.Device;
import com.smartcare.model.User;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class DataStore {

    public final Map<Long, User> users = new ConcurrentHashMap<>();
    public final Map<String, Device> devices = new ConcurrentHashMap<>();
    public final List<CareRecord> records = new ArrayList<>();
    public final Map<String, Consumable> consumables = new ConcurrentHashMap<>();

    private final AtomicLong userSeq = new AtomicLong(2);
    private final AtomicLong recordSeq = new AtomicLong(1);

    public DataStore() {
        users.put(1L, new User(1L, "管理员", "18800000000", "admin123", LocalDateTime.now().minusDays(30), LocalDateTime.now(), true));
        users.put(2L, new User(2L, "演示用户", "18811112222", "123456", LocalDateTime.now().minusDays(2), LocalDateTime.now(), false));
    }

    public long nextUserId() {
        return userSeq.incrementAndGet();
    }

    public long nextRecordId() {
        return recordSeq.incrementAndGet();
    }
}
