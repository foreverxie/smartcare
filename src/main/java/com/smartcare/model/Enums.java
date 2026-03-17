package com.smartcare.model;

public class Enums {

    public enum DeviceStatus {
        IDLE, RUNNING, FAULT
    }

    public enum CareMode {
        STERILIZE, DEODORIZE, DRY, IRONING
    }

    public enum RecordStatus {
        IN_PROGRESS, FINISHED
    }

    private Enums() {
    }
}
