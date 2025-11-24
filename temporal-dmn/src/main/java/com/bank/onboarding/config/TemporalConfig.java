package com.bank.onboarding.config;

import com.bank.onboarding.activity.OnboardingActivitiesImpl;
import com.bank.onboarding.workflow.OnboardingWorkflowImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowClientOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.serviceclient.WorkflowServiceStubsOptions;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Slf4j
@Configuration
public class TemporalConfig {

    @Value("${temporal.target}")
    private String temporalTarget;

    @Value("${temporal.namespace}")
    private String namespace;

    @Value("${temporal.task-queue}")
    private String taskQueue;

    private WorkerFactory workerFactory;
    private WorkflowServiceStubs service;

    @Bean
    public WorkflowServiceStubs workflowServiceStubs() {
        log.info("Creating Temporal service stubs for target: {}", temporalTarget);
        service = WorkflowServiceStubs.newServiceStubs(
                WorkflowServiceStubsOptions.newBuilder()
                        .setTarget(temporalTarget)
                        .build());
        return service;
    }

    @Bean
    public WorkflowClient workflowClient(WorkflowServiceStubs service) {
        log.info("Creating Temporal workflow client for namespace: {}", namespace);
        return WorkflowClient.newInstance(service,
                WorkflowClientOptions.newBuilder()
                        .setNamespace(namespace)
                        .build());
    }

    @Bean
    public WorkerFactory workerFactory(WorkflowClient workflowClient,
                                      OnboardingActivitiesImpl activities) {
        log.info("Creating Temporal worker factory");
        workerFactory = WorkerFactory.newInstance(workflowClient);

        Worker worker = workerFactory.newWorker(taskQueue);
        worker.registerWorkflowImplementationTypes(OnboardingWorkflowImpl.class);
        worker.registerActivitiesImplementations(activities);

        log.info("Registered workflow and activities on task queue: {}", taskQueue);

        log.info("Starting Temporal worker...");
        workerFactory.start();
        log.info("Temporal worker started successfully on task queue: {}", taskQueue);

        return workerFactory;
    }



    @PreDestroy
    public void stopWorker() {
        log.info("Stopping Temporal worker...");
        if (workerFactory != null) {
            workerFactory.shutdown();
            log.info("Temporal worker stopped");
        }
        if (service != null) {
            service.shutdown();
            log.info("Temporal service stubs shutdown");
        }
    }
}
