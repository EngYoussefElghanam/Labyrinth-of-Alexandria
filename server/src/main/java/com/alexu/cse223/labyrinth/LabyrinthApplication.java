package com.alexu.cse223.labyrinth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point for the HTTP server; domain rules must remain framework-independent. */
@SpringBootApplication
public class LabyrinthApplication {
    /** Creates the Spring Boot application entry point. */
    public LabyrinthApplication() {}

    /**
     * Launches the Spring Boot application.
     *
     * @param args command-line arguments forwarded to Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(LabyrinthApplication.class, args);
    }
}
