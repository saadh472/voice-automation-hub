package com.automation.voice.interpreter;

import com.automation.voice.model.Action;
import com.automation.voice.model.Device;
import com.automation.voice.model.DeviceCommand;
import com.automation.voice.visitor.CommandValidationVisitor;

/**
 * <b>TerminalExpression</b> of the Interpreter pattern and <b>Leaf</b> of the Composite
 * pattern: one action on one device, e.g. {@code DIM(bedroom light, 30)}.
 */
public final class DeviceCommandExpression implements CommandExpression {

    private final String deviceName;
    private final Action action;
    private final Integer parameter;
    private final double confidence;

    public DeviceCommandExpression(String deviceName, Action action, Integer parameter, double confidence) {
        this.deviceName = deviceName;
        this.action = action;
        this.parameter = parameter;
        this.confidence = Math.max(0.0, Math.min(1.0, confidence));
    }

    @Override
    public void interpret(InterpretationContext context) {
        Device device = context.getDevices().findByName(deviceName)
                .orElseThrow(() -> new InterpretationException("I don't know a device called '" + deviceName + "'."));

        device.accept(new CommandValidationVisitor(action, parameter)).ifPresent(problem -> {
            throw new InterpretationException(problem);
        });

        context.addCommand(new DeviceCommand(deviceName, action, parameter));
    }

    @Override
    public double getConfidence() {
        return confidence;
    }

    @Override
    public String describe() {
        return action + "(" + deviceName + (parameter != null ? ", " + parameter : "") + ")";
    }

    public String getDeviceName() {
        return deviceName;
    }

    public Action getAction() {
        return action;
    }

    public Integer getParameter() {
        return parameter;
    }
}
