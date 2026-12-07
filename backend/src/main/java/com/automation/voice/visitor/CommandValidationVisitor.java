package com.automation.voice.visitor;

import com.automation.voice.model.Action;
import com.automation.voice.model.Device;
import com.automation.voice.model.DoorLock;
import com.automation.voice.model.Fan;
import com.automation.voice.model.Light;
import com.automation.voice.model.Thermostat;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

import static com.automation.voice.model.Action.BRIGHTEN;
import static com.automation.voice.model.Action.DECREASE;
import static com.automation.voice.model.Action.DIM;
import static com.automation.voice.model.Action.INCREASE;
import static com.automation.voice.model.Action.LOCK;
import static com.automation.voice.model.Action.OFF;
import static com.automation.voice.model.Action.ON;
import static com.automation.voice.model.Action.SET;
import static com.automation.voice.model.Action.UNLOCK;

/**
 * Concrete visitor that checks whether a device supports an action and whether the value is
 * in range. Returns an explanation for the user, or empty when the command is valid.
 *
 * <p>The interpreter uses it to reject "dim the fan" before anything runs, and the parser uses
 * it to leave out devices that cannot take part in a group command, so "turn off everything"
 * never unlocks the front door.
 */
public class CommandValidationVisitor implements DeviceVisitor<Optional<String>> {

    private static final Set<Action> LIGHT_ACTIONS = EnumSet.of(ON, OFF, DIM, BRIGHTEN, SET, INCREASE, DECREASE);
    private static final Set<Action> THERMOSTAT_ACTIONS = EnumSet.of(ON, OFF, SET, INCREASE, DECREASE);
    private static final Set<Action> FAN_ACTIONS = EnumSet.of(ON, OFF, SET, INCREASE, DECREASE);
    private static final Set<Action> LOCK_ACTIONS = EnumSet.of(LOCK, UNLOCK);

    private final Action action;
    private final Integer parameter;

    public CommandValidationVisitor(Action action, Integer parameter) {
        this.action = action;
        this.parameter = parameter;
    }

    @Override
    public Optional<String> visit(Light light) {
        return supported(light, LIGHT_ACTIONS, "turn on/off, dim, brighten, or set brightness 0-100%")
                .or(() -> valueRequired(light, "a brightness from 0 to 100"))
                .or(() -> inRange(Light.MIN_BRIGHTNESS, Light.MAX_BRIGHTNESS,
                        "Brightness must be between 0 and 100%."));
    }

    @Override
    public Optional<String> visit(Thermostat thermostat) {
        return supported(thermostat, THERMOSTAT_ACTIONS, "turn on/off, turn up/down, or set 60-85°F")
                .or(() -> valueRequired(thermostat, "a temperature from 60 to 85°F"))
                .or(() -> inRange(Thermostat.MIN_TEMPERATURE, Thermostat.MAX_TEMPERATURE,
                        "Temperature must be between 60 and 85°F."));
    }

    @Override
    public Optional<String> visit(Fan fan) {
        return supported(fan, FAN_ACTIONS, "turn on/off, speed up/down, or set speed 0-3")
                .or(() -> valueRequired(fan, "a speed from 0 (off) to 3"))
                .or(() -> inRange(0, Fan.MAX_SPEED, "Fan speed must be between 0 (off) and 3."));
    }

    @Override
    public Optional<String> visit(DoorLock lock) {
        return supported(lock, LOCK_ACTIONS, "lock or unlock");
    }

    private Optional<String> supported(Device device, Set<Action> allowed, String capabilities) {
        if (allowed.contains(action)) {
            return Optional.empty();
        }
        return Optional.of(String.format("The %s can't %s. It can: %s.",
                device.getName(), action.verb(), capabilities));
    }

    private Optional<String> valueRequired(Device device, String expected) {
        if (action == SET && parameter == null) {
            return Optional.of(String.format("Set the %s to what? Give me %s.", device.getName(), expected));
        }
        return Optional.empty();
    }

    private Optional<String> inRange(int min, int max, String message) {
        if (parameter == null || action == OFF) {
            return Optional.empty();
        }
        return parameter < min || parameter > max ? Optional.of(message) : Optional.empty();
    }
}
