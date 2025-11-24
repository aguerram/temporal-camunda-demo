package com.bank.onboarding.workflow;

import com.bank.onboarding.activity.OnboardingActivities;
import com.bank.onboarding.model.*;
import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

public class OnboardingWorkflowImpl implements OnboardingWorkflow {

    private static final Logger logger = Workflow.getLogger(OnboardingWorkflowImpl.class);

    private final ActivityOptions activityOptions = ActivityOptions.newBuilder()
            .setStartToCloseTimeout(Duration.ofMinutes(5))
            .setRetryOptions(RetryOptions.newBuilder()
                    .setMaximumAttempts(3)
                    .build())
            .build();

    private final OnboardingActivities activities = Workflow.newActivityStub(
            OnboardingActivities.class, activityOptions);

    private String workflowId;
    private String customerName;
    private CustomerType customerType;
    private String salesPersonId;
    private QuestionnaireRequest questionnaire;
    private CustomerResponseRequest customerResponse;
    private SalesDecisionRequest salesDecision;
    private BigDecimal discountPercentage;
    private BigDecimal offerAmount;
    private int counterOfferCount = 0;
    private static final int MAX_COUNTER_OFFERS = 3;

    @Override
    public void startOnboarding(String workflowId, String customerName, CustomerType customerType,
                               String salesPersonId) {
        this.workflowId = workflowId;
        this.customerName = customerName;
        this.customerType = customerType;
        this.salesPersonId = salesPersonId;

        logger.info("Starting onboarding workflow with DMN for customer={}, workflowId={}", customerName, workflowId);

        activities.updateDatabase(workflowId, "ONBOARDING_STARTED",
                String.format("Customer: %s, Type: %s, Sales: %s", customerName, customerType, salesPersonId));

        // Wait for questionnaire submission
        logger.info("Waiting for questionnaire submission...");
        Workflow.await(() -> questionnaire != null);

        // Calculate offer using DMN
        logger.info("Questionnaire received, calculating offer using DMN...");
        discountPercentage = activities.calculateOfferUsingDmn(
                customerType,
                questionnaire.companySize(),
                questionnaire.annualRevenue(),
                questionnaire.transactionVolume()
        );

        // Calculate offer amount
        BigDecimal baseAmount = BigDecimal.valueOf(10000);
        BigDecimal discountAmount = baseAmount.multiply(discountPercentage)
                .divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP);
        offerAmount = baseAmount.subtract(discountAmount);

        activities.updateDatabase(workflowId, "OFFER_CALCULATED_WITH_DMN",
                String.format("Amount: %s, Discount: %s%% (calculated via DMN)", offerAmount, discountPercentage));

        // Send offer to customer
        activities.sendOffer(workflowId, customerName, offerAmount, discountPercentage);
        logger.info("Offer sent to customer, amount={}, discount={}% (DMN calculated)", offerAmount, discountPercentage);

        // Wait for customer response with 30-day timeout
        boolean responseReceived = Workflow.await(Duration.ofDays(30), () -> customerResponse != null);

        if (!responseReceived) {
            logger.warn("Customer response timeout for workflowId={}", workflowId);
            activities.notifyTimeout(workflowId, customerName);
            activities.updateDatabase(workflowId, "TIMEOUT", "Customer did not respond within 30 days");
            return;
        }

        // Process customer response
        processCustomerResponse();
    }

    @Override
    public void submitQuestionnaire(QuestionnaireRequest questionnaire) {
        logger.info("Questionnaire submitted for workflowId={}", workflowId);
        this.questionnaire = questionnaire;
        activities.updateDatabase(workflowId, "QUESTIONNAIRE_SUBMITTED",
                String.format("CompanySize: %s, Revenue: %s, Transactions: %s",
                        questionnaire.companySize(), questionnaire.annualRevenue(), questionnaire.transactionVolume()));
    }

    @Override
    public void customerResponse(CustomerResponseRequest response) {
        logger.info("Customer response received for workflowId={}, responseType={}",
                workflowId, response.responseType());
        this.customerResponse = response;
        activities.updateDatabase(workflowId, "CUSTOMER_RESPONSE",
                String.format("Type: %s, Requested Discount: %s", response.responseType(), response.requestedDiscount()));
    }

    @Override
    public void salesDecision(SalesDecisionRequest decision) {
        logger.info("Sales decision received for workflowId={}, decision={}",
                workflowId, decision.decision());
        this.salesDecision = decision;
        activities.updateDatabase(workflowId, "SALES_DECISION",
                String.format("Decision: %s, Final Discount: %s", decision.decision(), decision.finalDiscount()));
    }

    private void processCustomerResponse() {
        ResponseType responseType = customerResponse.responseType();
        logger.info("Processing customer response: {}", responseType);

        switch (responseType) {
            case ACCEPT:
                logger.info("Customer accepted the offer");
                activities.generateContract(workflowId, customerName, offerAmount);
                activities.updateDatabase(workflowId, "CONTRACT_GENERATED",
                        String.format("Final amount: %s", offerAmount));
                break;

            case REJECT:
                logger.info("Customer rejected the offer");
                activities.notifyRejection(workflowId, customerName);
                activities.updateDatabase(workflowId, "OFFER_REJECTED", "Customer declined the offer");
                break;

            case COUNTER_OFFER:
                handleCounterOffer();
                break;
        }
    }

    private void handleCounterOffer() {
        counterOfferCount++;
        logger.info("Counter offer received (attempt {}/{})", counterOfferCount, MAX_COUNTER_OFFERS);

        if (counterOfferCount > MAX_COUNTER_OFFERS) {
            logger.warn("Maximum counter offers reached, rejecting");
            activities.notifyRejection(workflowId, customerName);
            activities.updateDatabase(workflowId, "MAX_COUNTER_OFFERS_REACHED",
                    "Exceeded maximum number of counter offers");
            return;
        }

        BigDecimal requestedDiscount = customerResponse.requestedDiscount();
        activities.updateDatabase(workflowId, "COUNTER_OFFER_RECEIVED",
                String.format("Requested discount: %s%%, Attempt: %d", requestedDiscount, counterOfferCount));

        // Reset sales decision for new counter offer
        this.salesDecision = null;

        // Wait for sales team decision
        logger.info("Waiting for sales team decision on counter offer...");
        Workflow.await(() -> salesDecision != null);

        if ("ACCEPT".equals(salesDecision.decision())) {
            logger.info("Sales team accepted counter offer");
            BigDecimal finalDiscount = salesDecision.finalDiscount();
            BigDecimal baseAmount = BigDecimal.valueOf(10000);
            BigDecimal discountAmount = baseAmount.multiply(finalDiscount)
                    .divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP);
            BigDecimal finalAmount = baseAmount.subtract(discountAmount);

            activities.generateContract(workflowId, customerName, finalAmount);
            activities.updateDatabase(workflowId, "COUNTER_OFFER_ACCEPTED",
                    String.format("Final discount: %s%%, Final amount: %s", finalDiscount, finalAmount));
        } else {
            logger.info("Sales team rejected counter offer");
            activities.notifyRejection(workflowId, customerName);
            activities.updateDatabase(workflowId, "COUNTER_OFFER_REJECTED",
                    "Sales team declined the counter offer");
        }
    }
}
