package com.demo.temporal.activity;

import com.demo.common.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class EmailActivityImpl implements EmailActivity {

    private static final Logger logger = LoggerFactory.getLogger(EmailActivityImpl.class);

    @Autowired
    private EmailService emailService;

    @Override
    public void sendContractEmail(String companyName, String email) {
        logger.info("Sending contract email to: {}", email);
        emailService.sendContractEmail(companyName, email);
    }

    @Override
    public void sendRegretEmail(String companyName, String email, String reason) {
        logger.info("Sending regret email to: {}", email);
        emailService.sendRegretEmail(companyName, email, reason);
    }
}
