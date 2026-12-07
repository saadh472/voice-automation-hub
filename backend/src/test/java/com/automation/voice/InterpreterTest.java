package com.automation.voice;

import com.automation.voice.interpreter.InterpretationException;
import com.automation.voice.model.Action;
import com.automation.voice.model.DeviceCommand;
import com.automation.voice.model.Scene;
import com.automation.voice.service.InterpretationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static com.automation.voice.model.Action.BRIGHTEN;
import static com.automation.voice.model.Action.DIM;
import static com.automation.voice.model.Action.LOCK;
import static com.automation.voice.model.Action.OFF;
import static com.automation.voice.model.Action.ON;
import static com.automation.voice.model.Action.SET;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Sentence-to-command tests for the parser and interpreter. */
class InterpreterTest {

    private TestHub hub;

    @BeforeEach
    void setUp() {
        hub = new TestHub();
    }

    @ParameterizedTest(name = "\"{0}\" -> {2}({1}, {3})")
    @CsvSource(delimiter = '|', textBlock = """
            Turn on the living room light               | living room light | ON       |
            switch off the bedroom light                | bedroom light     | OFF      |
            turn the kitchen light on                   | kitchen light     | ON       |
            open the kitchen light                      | kitchen light     | ON       |
            turn on the kitchen                         | kitchen light     | ON       |
            turn on the lights in the kitchen           | kitchen light     | ON       |
            Dim the bedroom light                       | bedroom light     | DIM      |
            dim the bedroom light to 30%                | bedroom light     | DIM      | 30
            brighten the kitchen lamp                   | kitchen light     | BRIGHTEN |
            lower the brightness of the kitchen light   | kitchen light     | DIM      |
            turn up the living room light               | living room light | BRIGHTEN |
            set the kitchen light to 40                 | kitchen light     | SET      | 40
            Set thermostat to 72 degrees                | thermostat        | SET      | 72
            set the temperature to 70°F                 | thermostat        | SET      | 70
            turn up the heat                            | thermostat        | INCREASE |
            make it warmer                              | thermostat        | INCREASE |
            turn the heat down to 68                    | thermostat        | DECREASE | 68
            turn on the AC                              | thermostat        | ON       |
            turn on the fan                             | fan               | ON       |
            turn up the fan                             | fan               | INCREASE |
            set the fan to 2                            | fan               | SET      | 2
            fan speed 3                                 | fan               | SET      | 3
            can you turn off the fan please?            | fan               | OFF      |
            lock the door                               | door lock         | LOCK     |
            unlock the door                             | door lock         | UNLOCK   |
            please unlock the front door                | door lock         | UNLOCK   |
            open the door                               | door lock         | UNLOCK   |
            un-lock the door lock                       | door lock         | UNLOCK   |
            """)
    void interpretsSingleCommands(String text, String device, Action action, Integer parameter) {
        InterpretationResult result = hub.service.interpret(text);

        assertThat(result.commands()).containsExactly(new DeviceCommand(device, action, parameter));
    }

    @Test
    void joinsClausesAndCarriesTheActionForward() {
        assertThat(commands("turn on the kitchen light and the fan"))
                .containsExactly(cmd("kitchen light", ON), cmd("fan", ON));
    }

    @Test
    void roomOnlyClausesShareTheLightWordAndAction() {
        assertThat(commands("turn on the kitchen and bedroom lights"))
                .containsExactly(cmd("kitchen light", ON), cmd("bedroom light", ON));
    }

    @Test
    void carriesTheTargetValueBackToEarlierClauses() {
        assertThat(commands("set the bedroom and kitchen lights to 40"))
                .containsExactly(new DeviceCommand("bedroom light", SET, 40), new DeviceCommand("kitchen light", SET, 40));
    }

    @Test
    void sequencesDifferentActions() {
        InterpretationResult result = hub.service.interpret("turn on the living room light then set the thermostat to 70");

        assertThat(result.commands())
                .containsExactly(cmd("living room light", ON), new DeviceCommand("thermostat", SET, 70));
        assertThat(result.parseTree()).isEqualTo("sequence[ON(living room light), SET(thermostat, 70)]");
    }

    @Test
    void pluralLightsMeansAllLights() {
        InterpretationResult result = hub.service.interpret("turn off the lights");

        assertThat(result.commands())
                .containsExactly(cmd("living room light", OFF), cmd("bedroom light", OFF), cmd("kitchen light", OFF));
        assertThat(result.parseTree()).startsWith("all lights[");
    }

    @Test
    void turnOffEverythingNeverTouchesTheDoorLock() {
        assertThat(commands("switch off everything"))
                .extracting(DeviceCommand::device)
                .containsExactly("living room light", "bedroom light", "kitchen light", "thermostat", "fan");
    }

    @Test
    void pronounRefersToEarlierClause() {
        assertThat(commands("turn on the kitchen light and dim it"))
                .containsExactly(cmd("kitchen light", ON), cmd("kitchen light", DIM));
    }

    @Test
    void scenesExpandIntoTheirSteps() {
        InterpretationResult result = hub.service.interpret("Good night!");

        assertThat(result.scene()).isEqualTo("good night");
        assertThat(result.confidence()).isEqualTo(1.0);
        assertThat(result.commands()).contains(cmd("door lock", LOCK), new DeviceCommand("thermostat", SET, 68));
        assertThat(result.commands()).hasSize(6);
    }

    @Test
    void everySceneIsValidAgainstTheDevices() {
        for (Scene scene : hub.scenes.findAll()) {
            assertThat(hub.service.interpret(scene.triggers().get(0)).commands())
                    .as(scene.name())
                    .isEqualTo(scene.steps());
        }
    }

    @Test
    void itRefersToTheDevicesUsedLast() {
        hub.service.run("turn on the bedroom light");

        assertThat(commands("turn it off")).containsExactly(cmd("bedroom light", OFF));
    }

    @Test
    void theLightMeansTheMostRecentlyUsedLight() {
        hub.service.run("turn on the bedroom light");

        InterpretationResult result = hub.service.interpret("dim the light");

        assertThat(result.commands()).containsExactly(cmd("bedroom light", DIM));
        assertThat(result.alternatives()).containsExactly("Dim the living room light", "Dim the kitchen light");
    }

    @Test
    void ambiguousLightDefaultsWithLowConfidenceAndOffersAlternatives() {
        InterpretationResult result = hub.service.interpret("turn on the light");

        assertThat(result.commands()).containsExactly(cmd("living room light", ON));
        assertThat(result.confidence()).isLessThan(0.7);
        assertThat(result.alternatives()).containsExactly("Turn on the bedroom light", "Turn on the kitchen light");
    }

    @Test
    void explicitCommandsHaveHighConfidence() {
        assertThat(hub.service.interpret("turn on the kitchen light").confidence()).isGreaterThanOrEqualTo(0.9);
    }

    @Test
    void rejectsActionsADeviceCannotDo() {
        assertThatThrownBy(() -> hub.service.interpret("dim the fan"))
                .isInstanceOf(InterpretationException.class)
                .hasMessageContaining("fan can't dim");
    }

    @Test
    void doorLockDoesNotTurnOnOrOff() {
        assertThatThrownBy(() -> hub.service.interpret("turn off the door lock"))
                .hasMessageContaining("lock or unlock");
    }

    @Test
    void rejectsOutOfRangeValues() {
        assertThatThrownBy(() -> hub.service.interpret("set the thermostat to 99"))
                .hasMessageContaining("between 60 and 85");
        assertThatThrownBy(() -> hub.service.interpret("set the fan to 7"))
                .hasMessageContaining("between 0 (off) and 3");
    }

    @Test
    void setWithoutValueAsksForOne() {
        assertThatThrownBy(() -> hub.service.interpret("set the thermostat"))
                .hasMessageContaining("Set the thermostat to what?");
    }

    @Test
    void pronounWithNoHistoryAsksWhichDevice() {
        assertThatThrownBy(() -> hub.service.interpret("turn it off"))
                .hasMessageContaining("Which device should I turn off?");
    }

    @Test
    void greetsInsteadOfFailing() {
        assertThatThrownBy(() -> hub.service.interpret("hello"))
                .hasMessageStartingWith("Hello!");
    }

    @ParameterizedTest
    @ValueSource(strings = {"what can you do?", "is the kitchen light on?", "how do I turn on the fan"})
    void questionsGetHelpAndNeverRunAsCommands(String text) {
        assertThatThrownBy(() -> hub.service.interpret(text))
                .hasMessageStartingWith("I can switch lights on and off");
    }

    @ParameterizedTest
    @ValueSource(strings = {"blah blah", "the fantastic dinner", "order a pizza"})
    void nonsenseIsNotUnderstood(String text) {
        assertThatThrownBy(() -> hub.service.interpret(text))
                .hasMessageStartingWith("I didn't understand that");
    }

    @Test
    void rejectsBlankAndOverlongInput() {
        assertThatThrownBy(() -> hub.service.interpret("   ")).hasMessageContaining("Please say or type");
        assertThatThrownBy(() -> hub.service.interpret("a".repeat(501))).hasMessageContaining("too long");
    }

    private List<DeviceCommand> commands(String text) {
        return hub.service.interpret(text).commands();
    }

    private static DeviceCommand cmd(String device, Action action) {
        return new DeviceCommand(device, action);
    }
}
