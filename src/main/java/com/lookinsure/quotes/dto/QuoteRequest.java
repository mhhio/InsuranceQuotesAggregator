package com.lookinsure.quotes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Payload for creating or updating an insurance quote")
public class QuoteRequest {

    @Schema(description = "Type of insurance coverage", example = "Car", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "coverageType must not be blank")
    private String coverageType;

    @Schema(description = "Premium price (must be positive)", example = "1200.00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "price must not be null")
    @Positive(message = "price must be a positive number")
    private BigDecimal price;

    @Schema(description = "ID of the insurance provider", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "providerId must not be null")
    private Long providerId;

    public String getCoverageType() { return coverageType; }

    public void setCoverageType(String coverageType) { this.coverageType = coverageType; }

    public BigDecimal getPrice() { return price; }

    public void setPrice(BigDecimal price) { this.price = price; }

    public Long getProviderId() { return providerId; }

    public void setProviderId(Long providerId) { this.providerId = providerId; }
}
