package com.demo.common.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    public void sendContractEmail(String companyName, String email) {
        logger.info("======================================");
        logger.info("SENDING CONTRACT EMAIL");
        logger.info("To: {}", email);
        logger.info("Company: {}", companyName);
        logger.info("Subject: Congratulations! Your Service Contract is Ready");
        logger.info("Body: Dear {},\n\n" +
                "We are pleased to inform you that your company has been qualified for our " +
                "premium transaction monitoring and POS solutions.\n\n" +
                "Please find attached the contract for your review and signature.\n\n" +
                "Best regards,\n" +
                "Sales Team", companyName);
        logger.info("======================================");
    }

    public void sendRegretEmail(String companyName, String email, String reason) {
        logger.info("======================================");
        logger.info("SENDING REGRET EMAIL");
        logger.info("To: {}", email);
        logger.info("Company: {}", companyName);
        logger.info("Subject: Thank You for Your Interest");
        logger.info("Body: Dear {},\n\n" +
                "Thank you for your interest in our transaction monitoring and POS solutions.\n\n" +
                "After reviewing your application, we regret to inform you that your company " +
                "does not currently meet our qualification criteria.\n\n" +
                "Reason: {}\n\n" +
                "We encourage you to reapply in the future as your business grows.\n\n" +
                "Best regards,\n" +
                "Sales Team", companyName, reason);
        logger.info("======================================");
    }
}
