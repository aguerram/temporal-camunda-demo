package com.bank.onboarding.activity;

import com.bank.onboarding.model.CompanySize;
import com.bank.onboarding.model.CustomerType;
import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

import java.math.BigDecimal;

@ActivityInterface
public interface OnboardingActivities {

    @ActivityMethod
    BigDecimal calculateOfferUsingDmn(CustomerType customerType, CompanySize companySize,
                                      BigDecimal annualRevenue, Integer transactionVolume);

    @ActivityMethod
    void sendOffer(String workflowId, String customerName, BigDecimal offerAmount,
                   BigDecimal discountPercentage);

    @ActivityMethod
    void generateContract(String workflowId, String customerName, BigDecimal finalAmount);

    @ActivityMethod
    void notifyRejection(String workflowId, String customerName);

    @ActivityMethod
    void notifyTimeout(String workflowId, String customerName);

    @ActivityMethod
    void updateDatabase(String workflowId, String eventType, String eventData);
}
