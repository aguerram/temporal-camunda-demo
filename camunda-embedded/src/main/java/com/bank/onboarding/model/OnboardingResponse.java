package com.bank.onboarding.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OnboardingResponse(
    String workflowId,
    String customerName,
    CustomerType customerType,
    String salesPersonId,
    OnboardingStatus status,
    BigDecimal offerAmount,
    BigDecimal discountPercentage,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
