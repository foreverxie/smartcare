package com.smartcare.controller;

import com.smartcare.dto.DeviceDtos;
import com.smartcare.model.CareRecord;
import com.smartcare.model.Consumable;
import com.smartcare.model.Device;
import com.smartcare.service.PlatformService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final PlatformService platformService;

    public UserController(PlatformService platformService) {
        this.platformService = platformService;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(@RequestParam Long uid) {
        return platformService.dashboard(uid);
    }

    @GetMapping("/devices")
    public List<Device> myDevices(@RequestParam Long uid) {
        return platformService.myDevices(uid);
    }

    @PostMapping("/devices")
    public Device bind(@RequestParam Long uid, @Valid @RequestBody DeviceDtos.BindDeviceRequest request) {
        return platformService.bindDevice(uid, request);
    }

    @PutMapping("/devices")
    public Device update(@RequestParam Long uid, @Valid @RequestBody DeviceDtos.UpdateDeviceRequest request) {
        return platformService.updateDevice(uid, request);
    }

    @DeleteMapping("/devices/{did}")
    public void unbind(@RequestParam Long uid, @PathVariable String did) {
        platformService.unbindDevice(uid, did);
    }

    @PostMapping("/care/start")
    public Device startCare(@RequestParam Long uid, @Valid @RequestBody DeviceDtos.StartCareRequest request) {
        return platformService.startCare(uid, request);
    }

    @GetMapping("/records")
    public List<CareRecord> records(@RequestParam Long uid) {
        return platformService.records(uid);
    }

    @GetMapping("/consumables")
    public Map<String, Consumable> consumables(@RequestParam Long uid) {
        return platformService.myConsumables(uid);
    }
}
