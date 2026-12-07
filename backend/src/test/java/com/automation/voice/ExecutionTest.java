package com.automation.voice;

import com.automation.voice.model.Action;
import com.automation.voice.model.CommandResult;
import com.automation.voice.model.DeviceCommand;
import com.automation.voice.model.HistoryEntry;
import com.automation.voice.service.ExecutionReport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Device behaviour through the execution visitor, and the history it leaves behind. */
class ExecutionTest {

    private TestHub hub;

    @BeforeEach
    void setUp() {
        hub = new TestHub();
    }

    @Test
    void dimmingToAValueSetsBrightnessAndTurnsTheLightOn() {
        Map<String, Object> state = runOne("dim the bedroom light to 30").state();

        assertThat(state).containsEntry("brightness", 30).containsEntry("isOn", true);
    }

    @Test
    void dimmingStepsDownByTwentyAndTurnsOffAtZero() {
        hub.service.run("set the kitchen light to 20");

        CommandResult result = runOne("dim the kitchen light");

        assertThat(result.state()).containsEntry("brightness", 0).containsEntry("isOn", false);
    }

    @Test
    void thermostatStepsByTwoDegrees() {
        assertThat(runOne("turn up the heat").state()).containsEntry("temperature", 74);
        assertThat(runOne("make it cooler").state()).containsEntry("temperature", 72);
    }

    @Test
    void fanSpeedsUpOneStepAtATimeAndStopsAtThree() {
        assertThat(runOne("turn up the fan").state()).containsEntry("isOn", true).containsEntry("speed", 1);
        assertThat(runOne("turn up the fan").state()).containsEntry("speed", 2);
        assertThat(runOne("turn up the fan").state()).containsEntry("speed", 3);
        assertThat(runOne("turn up the fan").state()).containsEntry("speed", 3);
    }

    @Test
    void fanSpeedZeroTurnsItOff() {
        hub.service.run("turn on the fan");

        assertThat(runOne("set the fan to 0").state()).containsEntry("isOn", false);
    }

    @Test
    void lockingAnAlreadyLockedDoorIsReported() {
        CommandResult result = runOne("lock the door");

        assertThat(result.success()).isTrue();
        assertThat(result.message()).isEqualTo("Door lock is already locked");
        assertThat(result.state()).containsEntry("status", "LOCKED");
    }

    @Test
    void sceneChangesEveryDeviceInIt() {
        hub.service.run("turn on the lights");
        hub.service.run("unlock the door");

        ExecutionReport report = hub.service.run("good night").execution();

        assertThat(report.success()).isTrue();
        assertThat(report.results()).hasSize(6);
        assertThat(state("kitchen light")).containsEntry("isOn", false);
        assertThat(state("door lock")).containsEntry("locked", true);
        assertThat(state("thermostat")).containsEntry("temperature", 68);
    }

    @Test
    void directExecutionValidatesToo() {
        ExecutionReport report = hub.service.execute(
                List.of(new DeviceCommand("fan", Action.DIM), new DeviceCommand("toaster", Action.ON)), "bad", 1.0);

        assertThat(report.success()).isFalse();
        assertThat(report.results()).extracting(CommandResult::message)
                .containsExactly("The fan can't dim. It can: turn on/off, speed up/down, or set speed 0-3.",
                        "Unknown device: toaster");
    }

    @Test
    void historyKeepsTheRawTextNewestFirst() {
        hub.service.run("turn on the fan");
        hub.service.run("Set thermostat to 70");

        List<HistoryEntry> entries = hub.history.findAll();

        assertThat(entries).extracting(HistoryEntry::rawCommand)
                .containsExactly("Set thermostat to 70", "turn on the fan");
        assertThat(entries.get(0).success()).isTrue();
        assertThat(entries.get(0).id()).isGreaterThan(entries.get(1).id());
    }

    private CommandResult runOne(String text) {
        List<CommandResult> results = hub.service.run(text).execution().results();
        assertThat(results).hasSize(1);
        return results.get(0);
    }

    private Map<String, Object> state(String device) {
        return hub.devices.snapshot(hub.devices.findByName(device).orElseThrow());
    }
}
