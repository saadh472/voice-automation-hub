package com.automation.voice.repository;

import com.automation.voice.model.Action;
import com.automation.voice.model.DeviceCommand;
import com.automation.voice.model.Scene;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static com.automation.voice.model.Action.DIM;
import static com.automation.voice.model.Action.LOCK;
import static com.automation.voice.model.Action.OFF;
import static com.automation.voice.model.Action.ON;
import static com.automation.voice.model.Action.SET;

/**
 * Part of the <b>Shared Repository</b>: the scenes (predefined composite commands) users can
 * run by name, e.g. "good night" or "movie mode".
 */
@Repository
public class SceneRepository {

    private final Map<String, Scene> scenes = new LinkedHashMap<>();

    public SceneRepository() {
        add(new Scene("good night", "All lights and the fan off, door locked, thermostat to 68°F",
                List.of("good night", "goodnight", "bedtime", "night mode"),
                List.of(step("living room light", OFF), step("bedroom light", OFF), step("kitchen light", OFF),
                        step("fan", OFF), step("door lock", LOCK), step("thermostat", SET, 68))));

        add(new Scene("good morning", "Bedroom and kitchen lights on, thermostat to 72°F",
                List.of("good morning", "morning mode", "wake up"),
                List.of(step("bedroom light", ON), step("kitchen light", ON), step("thermostat", SET, 72))));

        add(new Scene("movie mode", "Living room dimmed to 20%, other lights off",
                List.of("movie mode", "movie time", "movie night", "cinema mode"),
                List.of(step("living room light", DIM, 20), step("bedroom light", OFF), step("kitchen light", OFF))));

        add(new Scene("away", "Everything off and the door locked",
                List.of("away mode", "leaving home", "im leaving", "i am leaving", "goodbye"),
                List.of(step("living room light", OFF), step("bedroom light", OFF), step("kitchen light", OFF),
                        step("fan", OFF), step("door lock", LOCK))));
    }

    public List<Scene> findAll() {
        return List.copyOf(scenes.values());
    }

    public Optional<Scene> findByName(String name) {
        return name == null ? Optional.empty() : Optional.ofNullable(scenes.get(name.trim().toLowerCase(Locale.ROOT)));
    }

    /** Finds a scene whose trigger phrase appears as whole words in already-normalized text. */
    public Optional<Scene> findByUtterance(String normalizedText) {
        String padded = " " + normalizedText.replaceAll("[,;]", " ").replaceAll("\\s+", " ").trim() + " ";
        return scenes.values().stream()
                .filter(scene -> scene.triggers().stream().anyMatch(t -> padded.contains(" " + t + " ")))
                .findFirst();
    }

    private void add(Scene scene) {
        scenes.put(scene.name(), scene);
    }

    private static DeviceCommand step(String device, Action action) {
        return new DeviceCommand(device, action);
    }

    private static DeviceCommand step(String device, Action action, int value) {
        return new DeviceCommand(device, action, value);
    }
}
