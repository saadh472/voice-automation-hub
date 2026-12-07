package com.automation.voice.model;

import java.util.Map;

/**
 * Outcome of executing one {@link DeviceCommand}.
 *
 * @param state the device's state after execution
 */
public record CommandResult(String device, Action action, Integer parameter,
                            boolean success, String message, Map<String, Object> state) {
}
