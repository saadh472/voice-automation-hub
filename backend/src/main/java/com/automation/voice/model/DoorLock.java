package com.automation.voice.model;

import com.automation.voice.visitor.DeviceVisitor;

/** Front door smart lock. Starts locked. It only understands lock/unlock, never on/off. */
public class DoorLock extends Device {

    private volatile boolean locked = true;

    public DoorLock(String name) {
        super(name, null, DeviceType.DOOR_LOCK);
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    @Override
    public <R> R accept(DeviceVisitor<R> visitor) {
        return visitor.visit(this);
    }
}
