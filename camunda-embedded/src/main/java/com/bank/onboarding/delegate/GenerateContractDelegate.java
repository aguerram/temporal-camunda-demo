package com.bank.onboarding.delegate;

import com.bank.onboarding.model.OnboardingStatus;
import com.bank.onboarding.repository.OnboardingViewRepository;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component("generateContractDelegate")
public class GenerateContractDelegate implements JavaDelegate {

    private final OnboardingViewRepository viewRepository;

    public GenerateContractDelegate(OnboardingViewRepository viewRepository) {
        this.viewRepository = viewRepository;
    }

    @Override
    public void execute(DelegateExecution execution) {
        String processInstanceId = execution.getProcessInstanceId();
        String customerName = (String) execution.getVariable("customerName");
        Double offerAmount = (Double) execution.getVariable("offerAmount");

        // Check if there's a finalDiscount from counter-offer
        Object finalDiscountObj = execution.getVariable("finalDiscount");
        if (finalDiscountObj != null) {
            Long finalDiscount = (Long) finalDiscountObj;
            BigDecimal baseAmount = BigDecimal.valueOf(10000);
            BigDecimal discount = BigDecimal.valueOf(finalDiscount);
            BigDecimal discountAmount = baseAmount.multiply(discount)
                    .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
            offerAmount = baseAmount.subtract(discountAmount).doubleValue();
        }

        final Double finalOfferAmount = offerAmount;

        log.info("Generating contract for customer={}, processInstanceId={}, finalAmount={}",
                customerName, processInstanceId, finalOfferAmount);

        // Update database
        viewRepository.findById(processInstanceId).ifPresent(view -> {
            view.setStatus(OnboardingStatus.CONTRACT_GENERATED);
            view.setOfferAmount(BigDecimal.valueOf(finalOfferAmount));
            viewRepository.save(view);
        });

        log.info("Contract generated successfully for customer={}", customerName);
    }
}
