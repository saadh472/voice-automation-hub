package com.automation.voice.composite;

import com.automation.voice.interpreter.DeviceCommandExpression;
import com.automation.voice.model.Scene;

/**
 * A predefined composite loaded from the shared {@link com.automation.voice.repository.SceneRepository},
 * e.g. "good night" means lights and fan off, door locked, thermostat at 68°F.
 */
public class SceneExpression extends CompositeCommandExpression {

    private final String sceneName;

    public SceneExpression(Scene scene) {
        super("scene '" + scene.name() + "'");
        this.sceneName = scene.name();
        scene.steps().forEach(step ->
                add(new DeviceCommandExpression(step.device(), step.action(), step.parameter(), 1.0)));
    }

    public String getSceneName() {
        return sceneName;
    }
}
