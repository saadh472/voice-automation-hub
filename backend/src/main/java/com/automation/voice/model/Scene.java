package com.automation.voice.model;

import java.util.List;

/**
 * A named, predefined group of commands such as "good night".
 *
 * @param name        canonical scene name
 * @param description what the scene does, shown in the UI
 * @param triggers    normalized phrases that activate the scene
 * @param steps       the commands the scene runs, in order
 */
public record Scene(String name, String description, List<String> triggers, List<DeviceCommand> steps) {

    public Scene {
        triggers = List.copyOf(triggers);
        steps = List.copyOf(steps);
    }
}
