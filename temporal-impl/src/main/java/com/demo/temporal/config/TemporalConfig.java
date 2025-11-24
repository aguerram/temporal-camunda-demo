package com.demo.temporal.config;

import com.demo.temporal.activity.EmailActivityImpl;
import com.demo.temporal.activity.QualificationActivityImpl;
import com.demo.temporal.workflow.SalesQualificationWorkflowImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowClientOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.serviceclient.WorkflowServiceStubsOptions;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TemporalConfig {

    @Value("${temporal.service-url:localhost:7233}")
    private String temporalServiceUrl;

    @Value("${temporal.namespace:default}")
    private String namespace;

    @Value("${temporal.task-queue:sales-qualification-queue}")
    private String taskQueue;

    @Autowired
    private QualificationActivityImpl qualificationActivity;

    @Autowired
    private EmailActivityImpl emailActivity;

    private WorkerFactory workerFactory;

    @Bean
    public WorkflowServiceStubs workflowServiceStubs() {
        return WorkflowServiceStubs.newServiceStubs(
                WorkflowServiceStubsOptions.newBuilder()
                        .setTarget(temporalServiceUrl)
                        .build()
        );
    }

    @Bean
    public WorkflowClient workflowClient(WorkflowServiceStubs workflowServiceStubs) {
        return WorkflowClient.newInstance(
                workflowServiceStubs,
                WorkflowClientOptions.newBuilder()
                        .setNamespace(namespace)
                        .build()
        );
    }

    @Bean
    public String taskQueue() {
        return taskQueue;
    }

    @PostConstruct
    public void startWorker() {
        workerFactory = WorkerFactory.newInstance(workflowClient(workflowServiceStubs()));
        Worker worker = workerFactory.newWorker(taskQueue);

        // Register workflow implementation
        worker.registerWorkflowImplementationTypes(SalesQualificationWorkflowImpl.class);

        // Register activity implementations
        worker.registerActivitiesImplementations(qualificationActivity, emailActivity);

        // Start the worker
        workerFactory.start();
    }

    @PreDestroy
    public void stopWorker() {
        if (workerFactory != null) {
            workerFactory.shutdown();
        }
    }
}
