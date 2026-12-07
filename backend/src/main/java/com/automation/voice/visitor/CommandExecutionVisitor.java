package com.automation.voice.visitor;

import com.automation.voice.model.Action;
import com.automation.voice.model.Device;
import com.automation.voice.model.DoorLock;
import com.automation.voice.model.Fan;
import com.automation.voice.model.Light;
import com.automation.voice.model.Thermostat;

/**
 * Concrete visitor that applies one action to a device and changes its state.
 *
 * <p>The same action means different things on different devices. INCREASE brightens a light,
 * raises a thermostat by 2°F and speeds a fan up one step. Double dispatch picks the right
 * branch without any {@code instanceof} or device-name checks.
 *
 * <p>When a parameter is present it is treated as an absolute target, so "turn the heat down to
 * 68" sets 68°F. Callers are expected to run {@link CommandValidationVisitor} first.
 */
public class CommandExecutionVisitor implements DeviceVisitor<ExecutionResult> {

    private static final int BRIGHTNESS_STEP = 20;

    private final Action action;
    private final Integer parameter;

    public CommandExecutionVisitor(Action action, Integer parameter) {
        this.action = action;
        this.parameter = parameter;
    }

    @Override
    public ExecutionResult visit(Light light) {
        String name = light.displayName();
        return switch (action) {
            case ON -> {
                if (parameter != null) {
                    light.setBrightness(parameter);
                } else if (light.getBrightness() == 0) {
                    light.setBrightness(Light.MAX_BRIGHTNESS);
                }
                light.setOn(light.getBrightness() > 0);
                yield ExecutionResult.ok("%s turned on (%d%%)", name, light.getBrightness());
            }
            case OFF -> {
                light.setOn(false);
                yield ExecutionResult.ok("%s turned off", name);
            }
            case BRIGHTEN, INCREASE -> {
                light.setBrightness(parameter != null ? parameter : light.getBrightness() + BRIGHTNESS_STEP);
                light.setOn(light.getBrightness() > 0);
                yield ExecutionResult.ok("%s brightened to %d%%", name, light.getBrightness());
            }
            case DIM, DECREASE -> {
                light.setBrightness(parameter != null ? parameter : light.getBrightness() - BRIGHTNESS_STEP);
                light.setOn(light.getBrightness() > 0);
                yield light.isOn()
                        ? ExecutionResult.ok("%s dimmed to %d%%", name, light.getBrightness())
                        : ExecutionResult.ok("%s dimmed all the way (off)", name);
            }
            case SET -> {
                light.setBrightness(parameter);
                light.setOn(light.getBrightness() > 0);
                yield ExecutionResult.ok("%s set to %d%%", name, light.getBrightness());
            }
            default -> unsupported(light);
        };
    }

    @Override
    public ExecutionResult visit(Thermostat thermostat) {
        String name = thermostat.displayName();
        return switch (action) {
            case ON -> {
                if (parameter != null) {
                    thermostat.setTemperature(parameter);
                }
                thermostat.setOn(true);
                yield ExecutionResult.ok("%s turned on (%d°F)", name, thermostat.getTemperature());
            }
            case OFF -> {
                thermostat.setOn(false);
                yield ExecutionResult.ok("%s turned off", name);
            }
            case INCREASE -> {
                thermostat.setTemperature(parameter != null ? parameter : thermostat.getTemperature() + Thermostat.STEP);
                thermostat.setOn(true);
                yield ExecutionResult.ok("%s raised to %d°F", name, thermostat.getTemperature());
            }
            case DECREASE -> {
                thermostat.setTemperature(parameter != null ? parameter : thermostat.getTemperature() - Thermostat.STEP);
                thermostat.setOn(true);
                yield ExecutionResult.ok("%s lowered to %d°F", name, thermostat.getTemperature());
            }
            case SET -> {
                thermostat.setTemperature(parameter);
                thermostat.setOn(true);
                yield ExecutionResult.ok("%s set to %d°F", name, thermostat.getTemperature());
            }
            default -> unsupported(thermostat);
        };
    }

    @Override
    public ExecutionResult visit(Fan fan) {
        String name = fan.displayName();
        return switch (action) {
            case ON -> parameter != null ? applySpeed(fan, parameter) : turnFanOn(fan);
            case OFF -> {
                fan.setOn(false);
                yield ExecutionResult.ok("%s turned off", name);
            }
            case INCREASE -> {
                if (parameter != null) {
                    yield applySpeed(fan, parameter);
                }
                if (!fan.isOn()) {
                    yield turnFanOn(fan);
                }
                fan.setSpeed(fan.getSpeed() + 1);
                yield ExecutionResult.ok("%s speed %d of %d", name, fan.getSpeed(), Fan.MAX_SPEED);
            }
            case DECREASE -> {
                if (parameter != null) {
                    yield applySpeed(fan, parameter);
                }
                if (!fan.isOn() || fan.getSpeed() <= Fan.MIN_SPEED) {
                    fan.setOn(false);
                    yield ExecutionResult.ok("%s turned off", name);
                }
                fan.setSpeed(fan.getSpeed() - 1);
                yield ExecutionResult.ok("%s speed %d of %d", name, fan.getSpeed(), Fan.MAX_SPEED);
            }
            case SET -> applySpeed(fan, parameter);
            default -> unsupported(fan);
        };
    }

    @Override
    public ExecutionResult visit(DoorLock lock) {
        String name = lock.displayName();
        return switch (action) {
            case LOCK -> {
                boolean already = lock.isLocked();
                lock.setLocked(true);
                yield ExecutionResult.ok(already ? "%s is already locked" : "%s locked", name);
            }
            case UNLOCK -> {
                boolean already = !lock.isLocked();
                lock.setLocked(false);
                yield ExecutionResult.ok(already ? "%s is already unlocked" : "%s unlocked", name);
            }
            default -> unsupported(lock);
        };
    }

    private ExecutionResult turnFanOn(Fan fan) {
        fan.setOn(true);
        return ExecutionResult.ok("%s turned on (speed %d)", fan.displayName(), fan.getSpeed());
    }

    private ExecutionResult applySpeed(Fan fan, int speed) {
        if (speed == 0) {
            fan.setOn(false);
            return ExecutionResult.ok("%s turned off", fan.displayName());
        }
        fan.setSpeed(speed);
        fan.setOn(true);
        return ExecutionResult.ok("%s set to speed %d", fan.displayName(), fan.getSpeed());
    }

    private ExecutionResult unsupported(Device device) {
        return ExecutionResult.failure(String.format("The %s can't %s.", device.getName(), action.verb()));
    }
}
