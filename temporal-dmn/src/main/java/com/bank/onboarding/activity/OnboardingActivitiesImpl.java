package com.bank.onboarding.activity;

import com.bank.onboarding.dmn.DmnService;
import com.bank.onboarding.model.*;
import com.bank.onboarding.repository.OnboardingEventRepository;
import com.bank.onboarding.repository.OnboardingViewRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Component
public class OnboardingActivitiesImpl implements OnboardingActivities {

    private final OnboardingViewRepository viewRepository;
    private final OnboardingEventRepository eventRepository;
    private final DmnService dmnService;

    public OnboardingActivitiesImpl(OnboardingViewRepository viewRepository,
                                   OnboardingEventRepository eventRepository,
                                   DmnService dmnService) {
        this.viewRepository = viewRepository;
        this.eventRepository = eventRepository;
        this.dmnService = dmnService;
    }

    @Override
    public BigDecimal calculateOfferUsingDmn(CustomerType customerType, CompanySize companySize,
                                            BigDecimal annualRevenue, Integer transactionVolume) {
        log.info("Calculating offer using DMN - customerType={}, companySize={}, annualRevenue={}, transactionVolume={}",
                customerType, companySize, annualRevenue, transactionVolume);

        // Use DMN service to calculate discount
        BigDecimal discountPercentage = dmnService.calculateDiscount(
                customerType.name(),
                annualRevenue,
                transactionVolume
        );

        log.info("DMN calculated discount: {}%", discountPercentage);

        return discountPercentage;
    }

    @Override
    public void sendOffer(String workflowId, String customerName, BigDecimal offerAmount,
                         BigDecimal discountPercentage) {
        log.info("Sending offer to customer={}, workflowId={}, offerAmount={}, discount={}%",
                customerName, workflowId, offerAmount, discountPercentage);

        // Update database
        viewRepository.findById(workflowId).ifPresent(view -> {
            view.setOfferAmount(offerAmount);
            view.setDiscountPercentage(discountPercentage);
            view.setStatus(OnboardingStatus.AWAITING_CUSTOMER_RESPONSE);
            viewRepository.save(view);
        });

        // In real scenario, this would send an email or notification
        log.info("Offer sent successfully to customer={}", customerName);
    }

    @Override
    public void generateContract(String workflowId, String customerName, BigDecimal finalAmount) {
        log.info("Generating contract for customer={}, workflowId={}, finalAmount={}",
                customerName, workflowId, finalAmount);

        // Update database
        viewRepository.findById(workflowId).ifPresent(view -> {
            view.setStatus(OnboardingStatus.CONTRACT_GENERATED);
            viewRepository.save(view);
        });

        // In real scenario, this would generate a PDF contract
        log.info("Contract generated successfully for customer={}", customerName);
    }

    @Override
    public void notifyRejection(String workflowId, String customerName) {
        log.info("Notifying rejection for customer={}, workflowId={}", customerName, workflowId);

        // Update database
        viewRepository.findById(workflowId).ifPresent(view -> {
            view.setStatus(OnboardingStatus.REJECTED);
            viewRepository.save(view);
        });

        log.info("Rejection notification sent to customer={}", customerName);
    }

    @Override
    public void notifyTimeout(String workflowId, String customerName) {
        log.info("Notifying timeout for customer={}, workflowId={}", customerName, workflowId);

        // Update database
        viewRepository.findById(workflowId).ifPresent(view -> {
            view.setStatus(OnboardingStatus.TIMEOUT);
            viewRepository.save(view);
        });

        log.info("Timeout notification sent for customer={}", customerName);
    }

    @Override
    public void updateDatabase(String workflowId, String eventType, String eventData) {
        log.info("Updating database for workflowId={}, eventType={}", workflowId, eventType);

        OnboardingEvent event = OnboardingEvent.builder()
                .workflowId(workflowId)
                .eventType(eventType)
                .eventData(eventData)
                .build();

        eventRepository.save(event);
        log.info("Event saved to database: {}", eventType);
    }
}
