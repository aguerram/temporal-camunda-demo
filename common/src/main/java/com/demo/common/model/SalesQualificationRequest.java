package com.demo.common.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesQualificationRequest implements Serializable {

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Contact email is required")
    private String contactEmail;

    @NotNull(message = "Interest in online monitoring is required")
    private Boolean interestedInOnlineMonitoring;

    @NotNull(message = "Interest in POS solution is required")
    private Boolean interestedInPOS;

    @NotNull(message = "Annual revenue is required")
    @Min(value = 0, message = "Annual revenue must be positive")
    private BigDecimal annualRevenue;

    @NotNull(message = "Number of employees is required")
    @Min(value = 1, message = "Number of employees must be at least 1")
    private Integer numberOfEmployees;

    @NotNull(message = "Current customer status is required")
    private Boolean isCurrentCustomer;
}
