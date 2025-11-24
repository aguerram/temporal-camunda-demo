package com.bank.onboarding.controller;

import com.bank.onboarding.model.*;
import com.bank.onboarding.repository.OnboardingViewRepository;
import com.bank.onboarding.workflow.OnboardingWorkflow;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/onboarding")
@CrossOrigin(origins = "*")
public class OnboardingController {

    private final WorkflowClient workflowClient;
    private final OnboardingViewRepository viewRepository;

    @Value("${temporal.task-queue}")
    private String taskQueue;

    public OnboardingController(WorkflowClient workflowClient,
                              OnboardingViewRepository viewRepository) {
        this.workflowClient = workflowClient;
        this.viewRepository = viewRepository;
    }

    @PostMapping("/start")
    public ResponseEntity<Map<String, String>> startOnboarding(@RequestBody StartOnboardingRequest request) {
        log.info("Starting onboarding for customer={}, type={}", request.customerName(), request.customerType());

        String workflowId = "onboarding-" + UUID.randomUUID();

        try {
            // Create workflow options
            WorkflowOptions options = WorkflowOptions.newBuilder()
                    .setWorkflowId(workflowId)
                    .setTaskQueue(taskQueue)
                    .build();

            // Create workflow stub
            OnboardingWorkflow workflow = workflowClient.newWorkflowStub(OnboardingWorkflow.class, options);

            // Start workflow asynchronously
            WorkflowClient.start(workflow::startOnboarding, workflowId, request.customerName(),
                    request.customerType(), request.salesPersonId());

            // Save initial view to database
            OnboardingView view = OnboardingView.builder()
                    .workflowId(workflowId)
                    .customerName(request.customerName())
                    .customerType(request.customerType())
                    .salesPersonId(request.salesPersonId())
                    .status(OnboardingStatus.STARTED)
                    .build();
            viewRepository.save(view);

            log.info("Onboarding workflow started successfully with workflowId={}", workflowId);

            return ResponseEntity.ok(Map.of(
                    "workflowId", workflowId,
                    "message", "Onboarding started successfully"
            ));
        } catch (Exception e) {
            log.error("Error starting onboarding workflow", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Failed to start onboarding: " + e.getMessage()
            ));
        }
    }

    @PostMapping("/{workflowId}/questionnaire")
    public ResponseEntity<Map<String, String>> submitQuestionnaire(
            @PathVariable String workflowId,
            @RequestBody QuestionnaireRequest request) {
        log.info("Submitting questionnaire for workflowId={}", workflowId);

        try {
            OnboardingWorkflow workflow = workflowClient.newWorkflowStub(OnboardingWorkflow.class, workflowId);
            workflow.submitQuestionnaire(request);

            // Update status in database
            viewRepository.findById(workflowId).ifPresent(view -> {
                view.setStatus(OnboardingStatus.QUESTIONNAIRE_PENDING);
                viewRepository.save(view);
            });

            log.info("Questionnaire submitted successfully for workflowId={}", workflowId);

            return ResponseEntity.ok(Map.of(
                    "message", "Questionnaire submitted successfully"
            ));
        } catch (Exception e) {
            log.error("Error submitting questionnaire for workflowId={}", workflowId, e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Failed to submit questionnaire: " + e.getMessage()
            ));
        }
    }

    @PostMapping("/{workflowId}/customer-response")
    public ResponseEntity<Map<String, String>> customerResponse(
            @PathVariable String workflowId,
            @RequestBody CustomerResponseRequest request) {
        log.info("Submitting customer response for workflowId={}, responseType={}",
                workflowId, request.responseType());

        try {
            OnboardingWorkflow workflow = workflowClient.newWorkflowStub(OnboardingWorkflow.class, workflowId);
            workflow.customerResponse(request);

            log.info("Customer response submitted successfully for workflowId={}", workflowId);

            return ResponseEntity.ok(Map.of(
                    "message", "Customer response submitted successfully"
            ));
        } catch (Exception e) {
            log.error("Error submitting customer response for workflowId={}", workflowId, e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Failed to submit customer response: " + e.getMessage()
            ));
        }
    }

    @PostMapping("/{workflowId}/sales-decision")
    public ResponseEntity<Map<String, String>> salesDecision(
            @PathVariable String workflowId,
            @RequestBody SalesDecisionRequest request) {
        log.info("Submitting sales decision for workflowId={}, decision={}",
                workflowId, request.decision());

        try {
            OnboardingWorkflow workflow = workflowClient.newWorkflowStub(OnboardingWorkflow.class, workflowId);
            workflow.salesDecision(request);

            log.info("Sales decision submitted successfully for workflowId={}", workflowId);

            return ResponseEntity.ok(Map.of(
                    "message", "Sales decision submitted successfully"
            ));
        } catch (Exception e) {
            log.error("Error submitting sales decision for workflowId={}", workflowId, e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Failed to submit sales decision: " + e.getMessage()
            ));
        }
    }

    @GetMapping("/list")
    public ResponseEntity<List<OnboardingResponse>> listOnboardings() {
        log.info("Fetching all onboardings");

        try {
            List<OnboardingResponse> onboardings = viewRepository.findAll().stream()
                    .map(view -> new OnboardingResponse(
                            view.getWorkflowId(),
                            view.getCustomerName(),
                            view.getCustomerType(),
                            view.getSalesPersonId(),
                            view.getStatus(),
                            view.getOfferAmount(),
                            view.getDiscountPercentage(),
                            view.getCreatedAt(),
                            view.getUpdatedAt()
                    ))
                    .collect(Collectors.toList());

            log.info("Found {} onboardings", onboardings.size());
            return ResponseEntity.ok(onboardings);
        } catch (Exception e) {
            log.error("Error fetching onboardings", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{workflowId}")
    public ResponseEntity<OnboardingResponse> getOnboarding(@PathVariable String workflowId) {
        log.info("Fetching onboarding details for workflowId={}", workflowId);

        try {
            return viewRepository.findById(workflowId)
                    .map(view -> new OnboardingResponse(
                            view.getWorkflowId(),
                            view.getCustomerName(),
                            view.getCustomerType(),
                            view.getSalesPersonId(),
                            view.getStatus(),
                            view.getOfferAmount(),
                            view.getDiscountPercentage(),
                            view.getCreatedAt(),
                            view.getUpdatedAt()
                    ))
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("Error fetching onboarding for workflowId={}", workflowId, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
