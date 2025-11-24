package com.demo.common.service;

import com.demo.common.model.QualificationResult;
import com.demo.common.model.SalesQualificationRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class QualificationService {

    private static final BigDecimal MIN_REVENUE = new BigDecimal("500000");
    private static final int MIN_EMPLOYEES = 50;

    public QualificationResult evaluateQualification(SalesQualificationRequest request) {
        boolean qualified = false;
        StringBuilder reason = new StringBuilder();

        // Must be a current customer
        if (!request.getIsCurrentCustomer()) {
            reason.append("Not a current customer. ");
            return QualificationResult.builder()
                    .qualified(false)
                    .reason(reason.toString())
                    .build();
        }

        // Must show interest in at least one solution
        if (!request.getInterestedInOnlineMonitoring() && !request.getInterestedInPOS()) {
            reason.append("No interest in offered solutions. ");
            return QualificationResult.builder()
                    .qualified(false)
                    .reason(reason.toString())
                    .build();
        }

        // Check revenue threshold
        if (request.getAnnualRevenue().compareTo(MIN_REVENUE) < 0) {
            reason.append("Annual revenue below minimum threshold ($500,000). ");
        }

        // Check employee count threshold
        if (request.getNumberOfEmployees() < MIN_EMPLOYEES) {
            reason.append("Number of employees below minimum threshold (50). ");
        }

        // Qualified if both thresholds are met
        if (request.getAnnualRevenue().compareTo(MIN_REVENUE) >= 0
            && request.getNumberOfEmployees() >= MIN_EMPLOYEES) {
            qualified = true;
            reason = new StringBuilder("Meets all qualification criteria. ");
        }

        return QualificationResult.builder()
                .qualified(qualified)
                .reason(reason.toString().trim())
                .build();
    }
}
