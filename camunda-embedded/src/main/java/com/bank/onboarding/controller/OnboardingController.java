package com.bank.onboarding.controller;

import com.bank.onboarding.model.*;
import com.bank.onboarding.repository.OnboardingViewRepository;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.TaskService;
import org.camunda.bpm.engine.runtime.MessageCorrelationResult;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.camunda.bpm.engine.task.Task;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/onboarding")
@CrossOrigin(origins = "*")
public class OnboardingController {

    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final OnboardingViewRepository viewRepository;

    public OnboardingController(RuntimeService runtimeService,
                              TaskService taskService,
                              OnboardingViewRepository viewRepository) {
        this.runtimeService = runtimeService;
        this.taskService = taskService;
        this.viewRepository = viewRepository;
    }

    @PostMapping("/start")
    public ResponseEntity<Map<String, String>> startOnboarding(@RequestBody StartOnboardingRequest request) {
        log.info("Starting onboarding for customer={}, type={}", request.customerName(), request.customerType());

        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("customerName", request.customerName());
            variables.put("customerType", request.customerType().name());
            variables.put("salesPersonId", request.salesPersonId());

            ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(
                    "onboarding-process", variables);

            String processInstanceId = processInstance.getProcessInstanceId();

            // Save initial view to database
            OnboardingView view = OnboardingView.builder()
                    .workflowId(processInstanceId)
                    .customerName(request.customerName())
                    .customerType(request.customerType())
                    .salesPersonId(request.salesPersonId())
                    .status(OnboardingStatus.STARTED)
                    .build();
            viewRepository.save(view);

            log.info("Onboarding process started successfully with processInstanceId={}", processInstanceId);

            return ResponseEntity.ok(Map.of(
                    "processInstanceId", processInstanceId,
                    "message", "Onboarding started successfully"
            ));
        } catch (Exception e) {
            log.error("Error starting onboarding process", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Failed to start onboarding: " + e.getMessage()
            ));
        }
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<Map<String, Object>>> getTasks() {
        log.info("Fetching all pending tasks");

        try {
            List<Task> tasks = taskService.createTaskQuery()
                    .orderByTaskCreateTime()
                    .desc()
                    .list();

            List<Map<String, Object>> taskList = tasks.stream()
                    .map(task -> {
                        Map<String, Object> taskInfo = new HashMap<>();
                        taskInfo.put("taskId", task.getId());
                        taskInfo.put("taskName", task.getName());
                        taskInfo.put("processInstanceId", task.getProcessInstanceId());
                        taskInfo.put("created", task.getCreateTime());

                        // Get process variables
                        Map<String, Object> variables = taskService.getVariables(task.getId());
                        taskInfo.put("customerName", variables.get("customerName"));
                        taskInfo.put("variables", variables);

                        return taskInfo;
                    })
                    .collect(Collectors.toList());

            log.info("Found {} pending tasks", taskList.size());
            return ResponseEntity.ok(taskList);
        } catch (Exception e) {
            log.error("Error fetching tasks", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/tasks/{taskId}/complete")
    public ResponseEntity<Map<String, String>> completeTask(
            @PathVariable String taskId,
            @RequestBody Map<String, Object> variables) {
        log.info("Completing task={}, variables={}", taskId, variables);

        try {
            taskService.complete(taskId, variables);

            log.info("Task completed successfully: {}", taskId);

            return ResponseEntity.ok(Map.of(
                    "message", "Task completed successfully"
            ));
        } catch (Exception e) {
            log.error("Error completing task={}", taskId, e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Failed to complete task: " + e.getMessage()
            ));
        }
    }

    @PostMapping("/customer-response")
    public ResponseEntity<Map<String, String>> customerResponse(@RequestBody Map<String, Object> request) {
        String processInstanceId = (String) request.get("processInstanceId");
        String responseType = (String) request.get("responseType");

        log.info("Submitting customer response for processInstanceId={}, responseType={}",
                processInstanceId, responseType);

        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("responseType", responseType);

            if ("COUNTER_OFFER".equals(responseType)) {
                Object requestedDiscount = request.get("requestedDiscount");
                if (requestedDiscount != null) {
                    variables.put("requestedDiscount", requestedDiscount);
                }
            }

            MessageCorrelationResult result = runtimeService.createMessageCorrelation("CustomerResponse")
                    .processInstanceId(processInstanceId)
                    .setVariables(variables)
                    .correlateWithResult();

            log.info("Customer response submitted successfully for processInstanceId={}", processInstanceId);

            return ResponseEntity.ok(Map.of(
                    "message", "Customer response submitted successfully"
            ));
        } catch (Exception e) {
            log.error("Error submitting customer response for processInstanceId={}", processInstanceId, e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Failed to submit customer response: " + e.getMessage()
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

    @GetMapping("/{processInstanceId}")
    public ResponseEntity<OnboardingResponse> getOnboarding(@PathVariable String processInstanceId) {
        log.info("Fetching onboarding details for processInstanceId={}", processInstanceId);

        try {
            return viewRepository.findById(processInstanceId)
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
            log.error("Error fetching onboarding for processInstanceId={}", processInstanceId, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
