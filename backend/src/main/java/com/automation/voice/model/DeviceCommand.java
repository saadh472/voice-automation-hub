package com.automation.voice.model;

import java.util.Locale;

/**
 * One executable instruction for one device. It is what interpretation produces and what
 * execution consumes, and it is also the JSON body clients send to {@code /api/execute}.
 *
 * @param device    device name, e.g. "kitchen light"
 * @param action    what to do
 * @param parameter optional target value (brightness %, temperature °F or fan speed)
 */
public record DeviceCommand(String device, Action action, Integer parameter) {

    public DeviceCommand {
        if (device == null || device.isBlank()) {
            throw new IllegalArgumentException("Device is required");
        }
        if (action == null) {
            throw new IllegalArgumentException("Action is required");
        }
        device = device.trim().toLowerCase(Locale.ROOT);
    }

    public DeviceCommand(String device, Action action) {
        this(device, action, null);
    }
}
