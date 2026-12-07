package com.automation.voice.model;

import com.automation.voice.visitor.DeviceVisitor;

/** Ceiling fan with three speeds. Speed is remembered while the fan is off. */
public class Fan extends Device {

    public static final int MIN_SPEED = 1;
    public static final int MAX_SPEED = 3;

    private volatile boolean on;
    private volatile int speed = MIN_SPEED;

    public Fan(String name) {
        super(name, null, DeviceType.FAN);
    }

    public boolean isOn() {
        return on;
    }

    public void setOn(boolean on) {
        this.on = on;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int value) {
        this.speed = Math.max(MIN_SPEED, Math.min(MAX_SPEED, value));
    }

    @Override
    public <R> R accept(DeviceVisitor<R> visitor) {
        return visitor.visit(this);
    }
}
