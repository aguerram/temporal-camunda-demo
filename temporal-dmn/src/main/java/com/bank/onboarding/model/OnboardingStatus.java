package com.bank.onboarding.model;

public enum OnboardingStatus {
    STARTED,
    QUESTIONNAIRE_PENDING,
    OFFER_SENT,
    AWAITING_CUSTOMER_RESPONSE,
    COUNTER_OFFER_PENDING,
    CONTRACT_GENERATED,
    COMPLETED,
    REJECTED,
    TIMEOUT
}
