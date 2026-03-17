package com.smartcare.controller;

import com.smartcare.service.PlatformService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final PlatformService platformService;

    public AdminController(PlatformService platformService) {
        this.platformService = platformService;
    }

    @GetMapping("/overview")
    public Map<String, Object> overview() {
        return platformService.adminOverview();
    }
}
