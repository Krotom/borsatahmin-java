package com.borsatahmin;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main Spring Boot Application
 */
@Slf4j
@SpringBootApplication
@EnableScheduling
public class BorsaTahminApplication {

    public static void main(String[] args) {
        log.info("Starting Borsa Tahmin Stock Prediction System");
        SpringApplication.run(BorsaTahminApplication.class, args);
        log.info("Application started successfully");
    }
}
