package com.bank.onboarding.model;

import java.math.BigDecimal;

public record QuestionnaireRequest(
    CompanySize companySize,
    BigDecimal annualRevenue,
    Integer transactionVolume
) {}
