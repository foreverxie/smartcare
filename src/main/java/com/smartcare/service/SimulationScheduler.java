package com.smartcare.service;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class SimulationScheduler {

    private final PlatformService platformService;

    public SimulationScheduler(PlatformService platformService) {
        this.platformService = platformService;
    }

    @Scheduled(fixedDelay = 5000)
    public void runTick() {
        platformService.tickSimulation();
    }
}
