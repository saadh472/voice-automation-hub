package com.automation.voice;

import com.automation.voice.interpreter.parser.CommandParser;
import com.automation.voice.repository.CommandHistoryRepository;
import com.automation.voice.repository.DeviceRepository;
import com.automation.voice.repository.SceneRepository;
import com.automation.voice.service.CommandService;

/** Builds a fresh hub without Spring, so each test starts from a clean house. */
final class TestHub {

    final DeviceRepository devices = new DeviceRepository();
    final SceneRepository scenes = new SceneRepository();
    final CommandHistoryRepository history = new CommandHistoryRepository();
    final CommandParser parser = new CommandParser(devices, scenes, history);
    final CommandService service = new CommandService(parser, devices, history);
}
