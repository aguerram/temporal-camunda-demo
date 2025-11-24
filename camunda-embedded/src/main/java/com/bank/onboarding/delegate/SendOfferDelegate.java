package com.bank.onboarding.delegate;

import com.bank.onboarding.model.OnboardingStatus;
import com.bank.onboarding.repository.OnboardingViewRepository;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Component("sendOfferDelegate")
public class SendOfferDelegate implements JavaDelegate {

    private final OnboardingViewRepository viewRepository;

    public SendOfferDelegate(OnboardingViewRepository viewRepository) {
        this.viewRepository = viewRepository;
    }

    @Override
    public void execute(DelegateExecution execution) {
        String processInstanceId = execution.getProcessInstanceId();
        String customerName = (String) execution.getVariable("customerName");
        Long discountPercentage = (Long) execution.getVariable("discountPercentage");

        log.info("Sending offer to customer={}, processInstanceId={}, discount={}%",
                customerName, processInstanceId, discountPercentage);

        // Calculate offer amount
        BigDecimal baseAmount = BigDecimal.valueOf(10000);
        BigDecimal discount = BigDecimal.valueOf(discountPercentage);
        BigDecimal discountAmount = baseAmount.multiply(discount)
                .divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP);
        BigDecimal offerAmount = baseAmount.subtract(discountAmount);

        // Set variables for later use
        execution.setVariable("offerAmount", offerAmount.doubleValue());

        // Update database
        viewRepository.findById(processInstanceId).ifPresent(view -> {
            view.setOfferAmount(offerAmount);
            view.setDiscountPercentage(discount);
            view.setStatus(OnboardingStatus.AWAITING_CUSTOMER_RESPONSE);
            viewRepository.save(view);
        });

        log.info("Offer sent to customer={}, amount={}, discount={}%",
                customerName, offerAmount, discountPercentage);
    }
}
