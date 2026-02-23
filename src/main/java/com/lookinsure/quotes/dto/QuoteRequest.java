package com.lookinsure.quotes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class QuoteRequest {

    @NotBlank(message = "coverageType must not be blank")
    private String coverageType;

    @NotNull(message = "price must not be null")
    @Positive(message = "price must be a positive number")
    private BigDecimal price;

    @NotNull(message = "providerId must not be null")
    private Long providerId;

    public String getCoverageType() { return coverageType; }

    public void setCoverageType(String coverageType) { this.coverageType = coverageType; }

    public BigDecimal getPrice() { return price; }

    public void setPrice(BigDecimal price) { this.price = price; }

    public Long getProviderId() { return providerId; }

    public void setProviderId(Long providerId) { this.providerId = providerId; }
}
