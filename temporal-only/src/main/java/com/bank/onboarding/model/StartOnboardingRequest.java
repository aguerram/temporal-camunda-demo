package com.bank.onboarding.model;

public record StartOnboardingRequest(
    String customerName,
    CustomerType customerType,
    String salesPersonId
) {}
