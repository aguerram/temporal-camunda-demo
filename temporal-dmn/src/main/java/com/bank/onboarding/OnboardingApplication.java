package com.bank.onboarding;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@Slf4j
@SpringBootApplication
public class OnboardingApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnboardingApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("==============================================");
        log.info("Application started successfully on port 8084");
        log.info("Web UI: http://localhost:8084");
        log.info("Temporal UI: http://localhost:8083");
        log.info("Using Temporal + DMN Hybrid Approach");
        log.info("==============================================");
    }
}
