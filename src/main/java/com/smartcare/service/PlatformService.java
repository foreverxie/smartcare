package com.smartcare.service;

import com.smartcare.dto.AuthDtos;
import com.smartcare.dto.DeviceDtos;
import com.smartcare.model.CareRecord;
import com.smartcare.model.Consumable;
import com.smartcare.model.Device;
import com.smartcare.model.Enums;
import com.smartcare.model.User;
import com.smartcare.security.JwtService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class PlatformService {

    private final DataStore store;
    private final JwtService jwtService;
    private final SimpMessagingTemplate messagingTemplate;

    public PlatformService(DataStore store, JwtService jwtService, SimpMessagingTemplate messagingTemplate) {
        this.store = store;
        this.jwtService = jwtService;
        this.messagingTemplate = messagingTemplate;
    }

    public AuthDtos.TokenResponse register(AuthDtos.RegisterRequest request) {
        long uid = store.nextUserId();
        User user = new User(uid, request.username(), request.phone(), request.password(), LocalDateTime.now(), LocalDateTime.now(), false);
        store.users.put(uid, user);
        return issueToken(user);
    }

    public AuthDtos.TokenResponse login(AuthDtos.LoginRequest request) {
        User user = store.users.values().stream()
                .filter(u -> u.phone().equals(request.phone()) && u.password().equals(request.password()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("手机号或密码错误"));
        User latest = new User(user.uid(), user.username(), user.phone(), user.password(), user.createTime(), LocalDateTime.now(), user.admin());
        store.users.put(latest.uid(), latest);
        return issueToken(latest);
    }

    private AuthDtos.TokenResponse issueToken(User user) {
        String role = user.admin() ? "ADMIN" : "USER";
        String token = jwtService.generateToken(user.uid(), role, user.username());
        return new AuthDtos.TokenResponse(token, role, user.uid(), user.username());
    }

    public List<Device> myDevices(Long uid) {
        return store.devices.values().stream().filter(d -> d.uid().equals(uid)).toList();
    }

    public Device bindDevice(Long uid, DeviceDtos.BindDeviceRequest request) {
        Device device = new Device(request.did(), uid, request.deviceName(), Enums.DeviceStatus.IDLE, 0, LocalDateTime.now());
        store.devices.put(device.did(), device);
        store.consumables.put(device.did(), new Consumable("C-" + device.did(), device.did(), 100, 100, LocalDateTime.now()));
        return device;
    }

    public Device updateDevice(Long uid, DeviceDtos.UpdateDeviceRequest request) {
        Device old = store.devices.get(request.did());
        if (old == null || !old.uid().equals(uid)) {
            throw new IllegalArgumentException("设备不存在");
        }
        Device updated = new Device(old.did(), old.uid(), request.deviceName(), request.status(), old.remainingSeconds(), old.bindTime());
        store.devices.put(updated.did(), updated);
        return updated;
    }

    public void unbindDevice(Long uid, String did) {
        Device old = store.devices.get(did);
        if (old != null && old.uid().equals(uid)) {
            store.devices.remove(did);
            store.consumables.remove(did);
        }
    }

    public Device startCare(Long uid, DeviceDtos.StartCareRequest request) {
        Device old = store.devices.get(request.did());
        if (old == null || !old.uid().equals(uid)) {
            throw new IllegalArgumentException("设备不存在");
        }
        int duration = request.durationSeconds() <= 0 ? 1800 : request.durationSeconds();
        Device running = new Device(old.did(), old.uid(), old.deviceName(), Enums.DeviceStatus.RUNNING, duration, old.bindTime());
        store.devices.put(running.did(), running);
        store.records.add(new CareRecord(store.nextRecordId(), uid, old.did(), request.mode(), LocalDateTime.now(), null, duration, Enums.RecordStatus.IN_PROGRESS));
        pushRealtime();
        return running;
    }

    public List<CareRecord> records(Long uid) {
        return store.records.stream().filter(r -> r.uid().equals(uid)).sorted(Comparator.comparing(CareRecord::startTime).reversed()).toList();
    }

    public Map<String, Object> dashboard(Long uid) {
        List<CareRecord> myRecords = records(uid);
        long dryCount = myRecords.stream().filter(r -> r.mode() == Enums.CareMode.DRY).count();
        long sterilizeCount = myRecords.stream().filter(r -> r.mode() == Enums.CareMode.STERILIZE).count();
        long ironingCount = myRecords.stream().filter(r -> r.mode() == Enums.CareMode.IRONING).count();
        long deodorizeCount = myRecords.stream().filter(r -> r.mode() == Enums.CareMode.DEODORIZE).count();
        List<Map<String, Object>> energyTrend = myRecords.stream().limit(7).map(r -> Map.of(
                "date", r.startTime().toLocalDate().toString(),
                "energy", Math.max(1, r.duration() / 300)
        )).toList();
        return Map.of(
                "totalCount", myRecords.size(),
                "modeRatio", Map.of("DRY", dryCount, "STERILIZE", sterilizeCount, "IRONING", ironingCount, "DEODORIZE", deodorizeCount),
                "energyTrend", energyTrend,
                "deviceList", myDevices(uid)
        );
    }

    public Map<String, Object> adminOverview() {
        return Map.of(
                "userCount", store.users.size(),
                "deviceCount", store.devices.size(),
                "runningCount", store.devices.values().stream().filter(d -> d.status() == Enums.DeviceStatus.RUNNING).count(),
                "recordCount", store.records.size(),
                "users", store.users.values(),
                "devices", store.devices.values()
        );
    }

    public void tickSimulation() {
        store.devices.values().forEach(device -> {
            if (device.status() == Enums.DeviceStatus.RUNNING && device.remainingSeconds() > 0) {
                Device next = new Device(device.did(), device.uid(), device.deviceName(), Enums.DeviceStatus.RUNNING, device.remainingSeconds() - 5, device.bindTime());
                if (next.remainingSeconds() <= 0) {
                    next = new Device(device.did(), device.uid(), device.deviceName(), Enums.DeviceStatus.IDLE, 0, device.bindTime());
                    finishRecord(device.did());
                    decayConsumable(device.did());
                }
                store.devices.put(next.did(), next);
            }
        });
        pushRealtime();
    }

    private void finishRecord(String did) {
        for (int i = store.records.size() - 1; i >= 0; i--) {
            CareRecord r = store.records.get(i);
            if (r.did().equals(did) && r.status() == Enums.RecordStatus.IN_PROGRESS) {
                store.records.set(i, new CareRecord(r.rid(), r.uid(), r.did(), r.mode(), r.startTime(), LocalDateTime.now(), r.duration(), Enums.RecordStatus.FINISHED));
                break;
            }
        }
    }

    private void decayConsumable(String did) {
        Consumable c = store.consumables.get(did);
        if (c != null) {
            store.consumables.put(did, new Consumable(c.cid(), c.did(), Math.max(0, c.filterLife() - 1), Math.max(0, c.fragranceLevel() - 2), LocalDateTime.now()));
        }
    }

    public Map<String, Consumable> myConsumables(Long uid) {
        return store.consumables.entrySet().stream()
                .filter(e -> {
                    Device d = store.devices.get(e.getKey());
                    return d != null && d.uid().equals(uid);
                })
                .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private void pushRealtime() {
        messagingTemplate.convertAndSend("/topic/device-status", store.devices.values());
    }
}
