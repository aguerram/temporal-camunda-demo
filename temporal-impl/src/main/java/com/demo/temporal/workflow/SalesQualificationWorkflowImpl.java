package com.demo.temporal.workflow;

import com.demo.common.model.QualificationResult;
import com.demo.common.model.SalesQualificationRequest;
import com.demo.temporal.activity.EmailActivity;
import com.demo.temporal.activity.QualificationActivity;
import io.temporal.activity.ActivityOptions;
import io.temporal.workflow.Workflow;

import java.time.Duration;

public class SalesQualificationWorkflowImpl implements SalesQualificationWorkflow {

    private final QualificationActivity qualificationActivity;
    private final EmailActivity emailActivity;

    public SalesQualificationWorkflowImpl() {
        ActivityOptions options = ActivityOptions.newBuilder()
                .setStartToCloseTimeout(Duration.ofMinutes(5))
                .build();

        this.qualificationActivity = Workflow.newActivityStub(QualificationActivity.class, options);
        this.emailActivity = Workflow.newActivityStub(EmailActivity.class, options);
    }

    @Override
    public void processSalesQualification(SalesQualificationRequest request) {
        // Step 1: Evaluate qualification
        QualificationResult result = qualificationActivity.evaluateQualification(request);

        // Step 2: Send appropriate email based on qualification result
        if (result.isQualified()) {
            emailActivity.sendContractEmail(request.getCompanyName(), request.getContactEmail());
        } else {
            emailActivity.sendRegretEmail(request.getCompanyName(), request.getContactEmail(), result.getReason());
        }
    }
}
