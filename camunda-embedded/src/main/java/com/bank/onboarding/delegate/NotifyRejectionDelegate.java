package com.bank.onboarding.delegate;

import com.bank.onboarding.model.OnboardingStatus;
import com.bank.onboarding.repository.OnboardingViewRepository;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Slf4j
@Component("notifyRejectionDelegate")
public class NotifyRejectionDelegate implements JavaDelegate {

    private final OnboardingViewRepository viewRepository;

    public NotifyRejectionDelegate(OnboardingViewRepository viewRepository) {
        this.viewRepository = viewRepository;
    }

    @Override
    public void execute(DelegateExecution execution) {
        String processInstanceId = execution.getProcessInstanceId();
        String customerName = (String) execution.getVariable("customerName");

        log.info("Notifying rejection for customer={}, processInstanceId={}",
                customerName, processInstanceId);

        // Update database
        viewRepository.findById(processInstanceId).ifPresent(view -> {
            view.setStatus(OnboardingStatus.REJECTED);
            viewRepository.save(view);
        });

        log.info("Rejection notification sent to customer={}", customerName);
    }
}
