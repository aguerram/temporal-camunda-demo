package com.bank.onboarding.workflow;

import com.bank.onboarding.model.*;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

@WorkflowInterface
public interface OnboardingWorkflow {

    @WorkflowMethod
    void startOnboarding(String workflowId, String customerName, CustomerType customerType,
                        String salesPersonId);

    @SignalMethod
    void submitQuestionnaire(QuestionnaireRequest questionnaire);

    @SignalMethod
    void customerResponse(CustomerResponseRequest response);

    @SignalMethod
    void salesDecision(SalesDecisionRequest decision);
}
