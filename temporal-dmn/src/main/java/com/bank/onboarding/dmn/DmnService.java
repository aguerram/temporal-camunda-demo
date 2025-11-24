package com.bank.onboarding.dmn;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.dmn.engine.DmnDecision;
import org.camunda.bpm.dmn.engine.DmnDecisionResult;
import org.camunda.bpm.dmn.engine.DmnEngine;
import org.camunda.bpm.dmn.engine.DmnEngineConfiguration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class DmnService {

    private DmnEngine dmnEngine;
    private DmnDecision discountDecision;

    @PostConstruct
    public void init() {
        log.info("Initializing DMN engine...");

        // Create DMN engine
        dmnEngine = DmnEngineConfiguration.createDefaultDmnEngineConfiguration()
                .buildEngine();

        // Load DMN decision files
        try {
            InputStream discountRulesStream = new ClassPathResource("dmn/discount-rules.dmn")
                    .getInputStream();
            discountDecision = dmnEngine.parseDecision("discount-decision", discountRulesStream);

            log.info("DMN engine initialized successfully");
            log.info("Loaded discount decision: {}", discountDecision.getName());
        } catch (Exception e) {
            log.error("Failed to initialize DMN engine", e);
            throw new RuntimeException("Failed to initialize DMN engine", e);
        }
    }

    public BigDecimal calculateDiscount(String customerType, BigDecimal annualRevenue, Integer transactionVolume) {
        log.info("Evaluating discount decision - customerType={}, annualRevenue={}, transactionVolume={}",
                customerType, annualRevenue, transactionVolume);

        try {
            // Prepare input variables
            Map<String, Object> variables = new HashMap<>();
            variables.put("customerType", customerType);
            variables.put("annualRevenue", annualRevenue.longValue());
            variables.put("transactionVolume", transactionVolume.longValue());

            // Evaluate decision
            DmnDecisionResult result = dmnEngine.evaluateDecision(discountDecision, variables);

            // Extract result
            Long discountPercentage = result.getSingleResult().getEntry("discountPercentage");

            log.info("DMN evaluation result: discount={}%", discountPercentage);

            return BigDecimal.valueOf(discountPercentage);
        } catch (Exception e) {
            log.error("Error evaluating DMN decision", e);
            // Return default discount on error
            return BigDecimal.valueOf(10);
        }
    }
}
