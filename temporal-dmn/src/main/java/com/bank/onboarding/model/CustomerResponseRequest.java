package com.bank.onboarding.model;

import java.math.BigDecimal;

public record CustomerResponseRequest(
    ResponseType responseType,
    BigDecimal requestedDiscount
) {}
