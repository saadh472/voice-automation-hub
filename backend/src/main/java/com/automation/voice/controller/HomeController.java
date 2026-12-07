package com.automation.voice.controller;

import com.automation.voice.dto.DeviceDto;
import com.automation.voice.model.Device;
import com.automation.voice.model.Scene;
import com.automation.voice.repository.CommandHistoryRepository;
import com.automation.voice.repository.DeviceRepository;
import com.automation.voice.repository.SceneRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Read-only REST endpoints for devices, scenes and health. */
@RestController
@RequestMapping("/api")
public class HomeController {

    private static final String VERSION = "2.0";

    private final DeviceRepository devices;
    private final SceneRepository scenes;
    private final CommandHistoryRepository history;

    public HomeController(DeviceRepository devices, SceneRepository scenes, CommandHistoryRepository history) {
        this.devices = devices;
        this.scenes = scenes;
        this.history = history;
    }

    @GetMapping("/devices")
    public Map<String, List<DeviceDto>> devices() {
        return Map.of("devices", devices.findAll().stream().map(this::toDto).toList());
    }

    @GetMapping("/devices/{name}")
    public DeviceDto device(@PathVariable String name) {
        return devices.findByName(name)
                .map(this::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Device not found: " + name));
    }

    @GetMapping("/scenes")
    public List<Scene> scenes() {
        return scenes.findAll();
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> health = new LinkedHashMap<>();
        health.put("status", "UP");
        health.put("version", VERSION);
        health.put("timestamp", LocalDateTime.now().toString());
        health.put("devices", devices.count());
        health.put("historySize", history.size());
        return health;
    }

    private DeviceDto toDto(Device device) {
        return new DeviceDto(device.getName(), device.getType(), device.getRoom(), devices.snapshot(device));
    }
}
