package com.automation.voice.model;

import com.automation.voice.visitor.DeviceVisitor;

/**
 * <b>Element</b> of the Visitor pattern.
 *
 * <p>Concrete devices only hold state. Everything that depends on both the device type and the
 * operation (validating, executing, reporting state) lives in a {@link DeviceVisitor}, so a
 * new operation means a new visitor rather than edits to all four device classes.
 */
public abstract class Device {

    private final String name;
    private final String room;
    private final DeviceType type;

    protected Device(String name, String room, DeviceType type) {
        this.name = name;
        this.room = room;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    /** Room the device is in, or {@code null} when it is not tied to one room. */
    public String getRoom() {
        return room;
    }

    public DeviceType getType() {
        return type;
    }

    /** Double dispatch: calls the {@code visit} overload for this concrete device type. */
    public abstract <R> R accept(DeviceVisitor<R> visitor);

    /** "living room light" becomes "Living room light". */
    public String displayName() {
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    @Override
    public String toString() {
        return name;
    }
}
