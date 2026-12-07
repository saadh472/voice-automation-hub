package com.automation.voice.interpreter;

import com.automation.voice.model.DeviceCommand;
import com.automation.voice.repository.DeviceRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>Context</b> of the Interpreter pattern: information shared by every node while a tree
 * is interpreted. It gives access to the shared device repository and collects the
 * commands the tree produces.
 *
 * <p>A new context is created for each utterance, so it never needs synchronization.
 */
public class InterpretationContext {

    private final DeviceRepository devices;
    private final List<DeviceCommand> commands = new ArrayList<>();

    public InterpretationContext(DeviceRepository devices) {
        this.devices = devices;
    }

    public DeviceRepository getDevices() {
        return devices;
    }

    public void addCommand(DeviceCommand command) {
        commands.add(command);
    }

    public List<DeviceCommand> getCommands() {
        return List.copyOf(commands);
    }
}
