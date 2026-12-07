package com.automation.voice.service;

import com.automation.voice.model.DeviceCommand;

import java.util.List;

/**
 * What a sentence was understood to mean.
 *
 * @param parseTree readable form of the expression tree, e.g. {@code sequence[ON(kitchen light), ON(fan)]}
 * @param scene     scene name when the sentence triggered one, otherwise {@code null}
 */
public record InterpretationResult(String rawCommand, List<DeviceCommand> commands, double confidence,
                                   List<String> alternatives, String parseTree, String scene) {
}
