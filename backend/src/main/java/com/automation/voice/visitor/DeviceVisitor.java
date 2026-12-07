package com.automation.voice.visitor;

import com.automation.voice.model.DoorLock;
import com.automation.voice.model.Fan;
import com.automation.voice.model.Light;
import com.automation.voice.model.Thermostat;

/**
 * <b>Visitor</b> of the Visitor pattern: one method per concrete device type.
 *
 * <p>Three operations are implemented as visitors:
 * <ul>
 *   <li>{@link CommandValidationVisitor} - can this device do this action with this value?</li>
 *   <li>{@link CommandExecutionVisitor} - apply the action and change device state</li>
 *   <li>{@link DeviceStateVisitor} - report device state as JSON-ready data</li>
 * </ul>
 *
 * @param <R> what the operation returns
 */
public interface DeviceVisitor<R> {

    R visit(Light light);

    R visit(Thermostat thermostat);

    R visit(Fan fan);

    R visit(DoorLock lock);
}
