package com.automation.voice.dto;

import com.automation.voice.model.DeviceType;

import java.util.Map;

/** A device and its current state, as returned by {@code GET /api/devices}. */
public record DeviceDto(String name, DeviceType type, String room, Map<String, Object> state) {
}
