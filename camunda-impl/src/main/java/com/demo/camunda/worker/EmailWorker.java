package com.demo.camunda.worker;

import com.demo.common.service.EmailService;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class EmailWorker {

    private static final Logger logger = LoggerFactory.getLogger(EmailWorker.class);

    @Autowired
    private EmailService emailService;

    @JobWorker(type = "send-contract-email")
    public void sendContractEmail(
            @Variable String companyName,
            @Variable String contactEmail) {

        logger.info("Sending contract email to: {}", contactEmail);
        emailService.sendContractEmail(companyName, contactEmail);
    }

    @JobWorker(type = "send-regret-email")
    public void sendRegretEmail(
            @Variable String companyName,
            @Variable String contactEmail,
            @Variable String reason) {

        logger.info("Sending regret email to: {}", contactEmail);
        emailService.sendRegretEmail(companyName, contactEmail, reason);
    }
}
