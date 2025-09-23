package com.tasky;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for Tasky Manager
 * A full-stack task management application with JWT authentication
 */
@SpringBootApplication
public class TaskyManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskyManagerApplication.class, args);
    }
}
