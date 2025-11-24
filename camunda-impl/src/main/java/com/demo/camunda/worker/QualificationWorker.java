package com.demo.camunda.worker;

import com.demo.common.model.QualificationResult;
import com.demo.common.model.SalesQualificationRequest;
import com.demo.common.service.QualificationService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Component
public class QualificationWorker {

    private static final Logger logger = LoggerFactory.getLogger(QualificationWorker.class);

    @Autowired
    private QualificationService qualificationService;

    @JobWorker(type = "evaluate-qualification")
    public Map<String, Object> evaluateQualification(
            final ActivatedJob job,
            @Variable String companyName,
            @Variable String contactEmail,
            @Variable Boolean interestedInOnlineMonitoring,
            @Variable Boolean interestedInPOS,
            @Variable BigDecimal annualRevenue,
            @Variable Integer numberOfEmployees,
            @Variable Boolean isCurrentCustomer) {

        logger.info("Evaluating qualification for company: {}", companyName);

        SalesQualificationRequest request = SalesQualificationRequest.builder()
                .companyName(companyName)
                .contactEmail(contactEmail)
                .interestedInOnlineMonitoring(interestedInOnlineMonitoring)
                .interestedInPOS(interestedInPOS)
                .annualRevenue(annualRevenue)
                .numberOfEmployees(numberOfEmployees)
                .isCurrentCustomer(isCurrentCustomer)
                .build();

        QualificationResult result = qualificationService.evaluateQualification(request);

        logger.info("Qualification result for {}: qualified={}, reason={}",
                companyName, result.isQualified(), result.getReason());

        Map<String, Object> variables = new HashMap<>();
        variables.put("qualified", result.isQualified());
        variables.put("reason", result.getReason());

        return variables;
    }
}
