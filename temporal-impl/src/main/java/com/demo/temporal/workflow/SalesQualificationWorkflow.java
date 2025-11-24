package com.demo.temporal.workflow;

import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;
import com.demo.common.model.SalesQualificationRequest;

@WorkflowInterface
public interface SalesQualificationWorkflow {

    @WorkflowMethod
    void processSalesQualification(SalesQualificationRequest request);
}
