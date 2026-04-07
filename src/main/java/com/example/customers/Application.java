package com.example.customers;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Customers application.
 * This Spring Boot application provides REST API for managing clients and their addresses.
 *
 * @see <a href="http://localhost:8080">Application Homepage</a>
 */
@SpringBootApplication
public class Application {
    /**
     * Main entry point for the application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
