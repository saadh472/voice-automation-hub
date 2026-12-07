package com.automation.voice.controller;

import com.automation.voice.dto.CommandRequest;
import com.automation.voice.dto.CommandResponse;
import com.automation.voice.dto.ExecuteRequest;
import com.automation.voice.model.HistoryEntry;
import com.automation.voice.repository.CommandHistoryRepository;
import com.automation.voice.service.CommandService;
import com.automation.voice.service.CommandService.CommandOutcome;
import com.automation.voice.service.ExecutionReport;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** REST endpoints for interpreting and executing commands. Errors are handled by {@link ApiExceptionHandler}. */
@RestController
@RequestMapping("/api")
public class CommandController {

    private final CommandService service;
    private final CommandHistoryRepository history;

    public CommandController(CommandService service, CommandHistoryRepository history) {
        this.service = service;
        this.history = history;
    }

    /** Interprets and executes a sentence in one round trip. This is what the UI uses. */
    @PostMapping("/commands")
    public CommandResponse run(@RequestBody CommandRequest request) {
        CommandOutcome outcome = service.run(request.command());
        return new CommandResponse(outcome.execution().success(), outcome.interpretation(), outcome.execution());
    }

    /** Shows how a sentence would be understood, without changing anything. */
    @PostMapping("/interpret")
    public CommandResponse interpret(@RequestBody CommandRequest request) {
        return new CommandResponse(true, service.interpret(request.command()), null);
    }

    /** Executes structured commands directly, e.g. from the device toggle buttons. */
    @PostMapping("/execute")
    public ResponseEntity<CommandResponse> execute(@RequestBody ExecuteRequest request) {
        double confidence = request.confidence() != null ? request.confidence() : 1.0;
        ExecutionReport report = service.execute(request.commands(), request.rawCommand(), confidence);
        HttpStatus status = report.success() ? HttpStatus.OK : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(new CommandResponse(report.success(), null, report));
    }

    /** Executed commands, newest first. */
    @GetMapping("/history")
    public List<HistoryEntry> history() {
        return history.findAll();
    }
}
