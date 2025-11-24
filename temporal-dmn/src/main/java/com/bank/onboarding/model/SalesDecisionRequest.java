package com.bank.onboarding.model;

import java.math.BigDecimal;

public record SalesDecisionRequest(
    String decision,  // ACCEPT or REJECT
    BigDecimal finalDiscount
) {}
