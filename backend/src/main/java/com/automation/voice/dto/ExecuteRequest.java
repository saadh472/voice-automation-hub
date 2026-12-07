package com.automation.voice.dto;

import com.automation.voice.model.DeviceCommand;

import java.util.List;

/**
 * Body of {@code POST /api/execute}.
 * <pre>{"commands": [{"device": "fan", "action": "ON"}], "rawCommand": "fan toggle"}</pre>
 */
public record ExecuteRequest(List<DeviceCommand> commands, String rawCommand, Double confidence) {
}
