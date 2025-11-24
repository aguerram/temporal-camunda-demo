package com.demo.temporal.activity;

import com.demo.common.model.QualificationResult;
import com.demo.common.model.SalesQualificationRequest;
import com.demo.common.service.QualificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class QualificationActivityImpl implements QualificationActivity {

    private static final Logger logger = LoggerFactory.getLogger(QualificationActivityImpl.class);

    @Autowired
    private QualificationService qualificationService;

    @Override
    public QualificationResult evaluateQualification(SalesQualificationRequest request) {
        logger.info("Evaluating qualification for company: {}", request.getCompanyName());
        QualificationResult result = qualificationService.evaluateQualification(request);
        logger.info("Qualification result for {}: qualified={}, reason={}",
                request.getCompanyName(), result.isQualified(), result.getReason());
        return result;
    }
}
