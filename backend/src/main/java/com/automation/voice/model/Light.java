package com.automation.voice.model;

import com.automation.voice.visitor.DeviceVisitor;

/** A dimmable light in a room. Brightness is a percentage (0-100). */
public class Light extends Device {

    public static final int MIN_BRIGHTNESS = 0;
    public static final int MAX_BRIGHTNESS = 100;

    private volatile boolean on;
    private volatile int brightness = MAX_BRIGHTNESS;

    public Light(String name, String room) {
        super(name, room, DeviceType.LIGHT);
    }

    public boolean isOn() {
        return on;
    }

    public void setOn(boolean on) {
        this.on = on;
    }

    public int getBrightness() {
        return brightness;
    }

    public void setBrightness(int value) {
        this.brightness = Math.max(MIN_BRIGHTNESS, Math.min(MAX_BRIGHTNESS, value));
    }

    @Override
    public <R> R accept(DeviceVisitor<R> visitor) {
        return visitor.visit(this);
    }
}
