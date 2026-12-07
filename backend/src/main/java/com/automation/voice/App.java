package com.automation.voice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Voice Automation Hub - Case Study 5.
 *
 * <p>Architectural style: <b>Interpreter</b> with a <b>Shared Repository</b>.
 * <ul>
 *   <li>{@code interpreter} - grammar classes (Interpreter pattern) and the parser that builds them</li>
 *   <li>{@code composite}   - multi-device commands and scenes (Composite pattern)</li>
 *   <li>{@code visitor}     - device-type specific behaviour (Visitor pattern)</li>
 *   <li>{@code repository}  - the shared data store every component reads and writes</li>
 *   <li>{@code service} / {@code controller} - orchestration and the REST API</li>
 * </ul>
 * All Spring beans are singletons managed by the IoC container (Singleton pattern).
 */
@SpringBootApplication
public class App {

    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
