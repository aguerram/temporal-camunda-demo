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
        log.info("Application started successfully on port 8082");
        log.info("Web UI: http://localhost:8082/index.html");
        log.info("Admin UI: http://localhost:8082/camunda/app (user: demo / demo)");
        log.info("==============================================");
    }
}
