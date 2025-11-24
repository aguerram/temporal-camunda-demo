package com.bank.onboarding.delegate;

import com.bank.onboarding.model.OnboardingStatus;
import com.bank.onboarding.repository.OnboardingViewRepository;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Slf4j
@Component("sendQuestionnaireDelegate")
public class SendQuestionnaireDelegate implements JavaDelegate {

    private final OnboardingViewRepository viewRepository;

    public SendQuestionnaireDelegate(OnboardingViewRepository viewRepository) {
        this.viewRepository = viewRepository;
    }

    @Override
    public void execute(DelegateExecution execution) {
        String processInstanceId = execution.getProcessInstanceId();
        String customerName = (String) execution.getVariable("customerName");

        log.info("Sending questionnaire to customer={}, processInstanceId={}",
                customerName, processInstanceId);

        // Update database status
        viewRepository.findById(processInstanceId).ifPresent(view -> {
            view.setStatus(OnboardingStatus.QUESTIONNAIRE_PENDING);
            viewRepository.save(view);
        });

        log.info("Questionnaire sent to customer={}", customerName);
    }
}
