package com.automation.voice.visitor;

import com.automation.voice.model.DoorLock;
import com.automation.voice.model.Fan;
import com.automation.voice.model.Light;
import com.automation.voice.model.Thermostat;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Concrete visitor that turns a device's state into JSON-ready data. Every device reports
 * {@code isOn} and {@code status}, plus the fields that only make sense for its type.
 */
public class DeviceStateVisitor implements DeviceVisitor<Map<String, Object>> {

    @Override
    public Map<String, Object> visit(Light light) {
        Map<String, Object> state = base(light.isOn(), light.isOn() ? "ON" : "OFF");
        state.put("brightness", light.getBrightness());
        return state;
    }

    @Override
    public Map<String, Object> visit(Thermostat thermostat) {
        Map<String, Object> state = base(thermostat.isOn(), thermostat.isOn() ? "ON" : "OFF");
        state.put("temperature", thermostat.getTemperature());
        return state;
    }

    @Override
    public Map<String, Object> visit(Fan fan) {
        Map<String, Object> state = base(fan.isOn(), fan.isOn() ? "ON" : "OFF");
        state.put("speed", fan.getSpeed());
        return state;
    }

    @Override
    public Map<String, Object> visit(DoorLock lock) {
        Map<String, Object> state = base(lock.isLocked(), lock.isLocked() ? "LOCKED" : "UNLOCKED");
        state.put("locked", lock.isLocked());
        return state;
    }

    private static Map<String, Object> base(boolean on, String status) {
        Map<String, Object> state = new LinkedHashMap<>();
        state.put("isOn", on);
        state.put("status", status);
        return state;
    }
}
