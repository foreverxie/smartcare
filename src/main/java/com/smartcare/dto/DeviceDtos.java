package com.smartcare.dto;

import com.smartcare.model.Enums;
import jakarta.validation.constraints.NotBlank;

public class DeviceDtos {

    public record BindDeviceRequest(@NotBlank String did, @NotBlank String deviceName) {
    }

    public record StartCareRequest(@NotBlank String did, Enums.CareMode mode, int durationSeconds) {
    }

    public record UpdateDeviceRequest(@NotBlank String did, @NotBlank String deviceName, Enums.DeviceStatus status) {
    }

    private DeviceDtos() {
    }
}
