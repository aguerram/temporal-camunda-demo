package com.demo.temporal.service;

import com.demo.common.model.SalesQualificationRequest;
import com.demo.temporal.workflow.SalesQualificationWorkflow;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class WorkflowService {

    @Autowired
    private WorkflowClient workflowClient;

    @Autowired
    private String taskQueue;

    public String startSalesQualificationProcess(SalesQualificationRequest request) {
        String workflowId = "sales-qualification-" + UUID.randomUUID();

        WorkflowOptions options = WorkflowOptions.newBuilder()
                .setWorkflowId(workflowId)
                .setTaskQueue(taskQueue)
                .build();

        SalesQualificationWorkflow workflow = workflowClient.newWorkflowStub(
                SalesQualificationWorkflow.class,
                options
        );

        // Start workflow asynchronously
        WorkflowClient.start(workflow::processSalesQualification, request);

        return workflowId;
    }
}
