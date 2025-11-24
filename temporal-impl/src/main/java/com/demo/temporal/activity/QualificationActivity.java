package com.demo.temporal.activity;

import com.demo.common.model.QualificationResult;
import com.demo.common.model.SalesQualificationRequest;
import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface QualificationActivity {

    @ActivityMethod
    QualificationResult evaluateQualification(SalesQualificationRequest request);
}
