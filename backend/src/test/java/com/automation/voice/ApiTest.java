package com.automation.voice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** End-to-end tests of the REST API with the real Spring context. */
@SpringBootTest
@AutoConfigureMockMvc
class ApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void runsACommandEndToEnd() throws Exception {
        mvc.perform(post("/api/commands").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"command\": \"set the kitchen light to 60\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.interpretation.commands[0].device").value("kitchen light"))
                .andExpect(jsonPath("$.interpretation.parseTree").value("SET(kitchen light, 60)"))
                .andExpect(jsonPath("$.execution.results[0].state.brightness").value(60))
                .andExpect(jsonPath("$.execution.results[0].state.isOn").value(true));
    }

    @Test
    void explainsCommandsItCannotRun() throws Exception {
        mvc.perform(post("/api/commands").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"command\": \"dim the fan\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error", containsString("can't dim")));
    }

    @Test
    void interpretDoesNotExecute() throws Exception {
        mvc.perform(post("/api/interpret").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"command\": \"turn on the fan\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.interpretation.commands[0].action").value("ON"))
                .andExpect(jsonPath("$.execution").doesNotExist());
    }

    @Test
    void executesStructuredCommandsWithCaseInsensitiveActions() throws Exception {
        mvc.perform(post("/api/execute").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"commands\": [{\"device\": \"Door Lock\", \"action\": \"unlock\"}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.execution.results[0].state.status").value("UNLOCKED"));
    }

    @Test
    void rejectsUnknownActions() throws Exception {
        mvc.perform(post("/api/execute").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"commands\": [{\"device\": \"fan\", \"action\": \"explode\"}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Unknown action: explode"));
    }

    @Test
    void rejectsMissingBody() throws Exception {
        mvc.perform(post("/api/commands").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void listsDevicesWithState() throws Exception {
        mvc.perform(get("/api/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.devices.length()").value(6))
                .andExpect(jsonPath("$.devices[0].name").value("living room light"))
                .andExpect(jsonPath("$.devices[0].type").value("LIGHT"))
                .andExpect(jsonPath("$.devices[0].state.status").exists());
    }

    @Test
    void unknownDeviceIs404() throws Exception {
        mvc.perform(get("/api/devices/toaster"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Device not found: toaster"));
    }

    @Test
    void listsScenesAndHealth() throws Exception {
        mvc.perform(get("/api/scenes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("good night"));
        mvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
