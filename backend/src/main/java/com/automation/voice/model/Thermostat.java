package com.automation.voice.model;

import com.automation.voice.visitor.DeviceVisitor;

/** Home thermostat. The target temperature is in °F, limited to a sensible home range. */
public class Thermostat extends Device {

    public static final int MIN_TEMPERATURE = 60;
    public static final int MAX_TEMPERATURE = 85;
    public static final int STEP = 2;

    private volatile boolean on;
    private volatile int temperature = 72;

    public Thermostat(String name) {
        super(name, null, DeviceType.THERMOSTAT);
    }

    public boolean isOn() {
        return on;
    }

    public void setOn(boolean on) {
        this.on = on;
    }

    public int getTemperature() {
        return temperature;
    }

    public void setTemperature(int value) {
        this.temperature = Math.max(MIN_TEMPERATURE, Math.min(MAX_TEMPERATURE, value));
    }

    @Override
    public <R> R accept(DeviceVisitor<R> visitor) {
        return visitor.visit(this);
    }
}
