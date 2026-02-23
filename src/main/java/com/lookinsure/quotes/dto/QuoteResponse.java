package com.lookinsure.quotes.dto;

import com.lookinsure.quotes.entity.Quote;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Insurance quote details returned by the API")
public class QuoteResponse {

    @Schema(description = "Unique quote identifier", example = "42")
    private Long id;

    @Schema(description = "Type of insurance coverage", example = "Car")
    private String coverageType;

    @Schema(description = "Premium price", example = "1200.00")
    private BigDecimal price;

    @Schema(description = "Provider that issued the quote")
    private ProviderResponse provider;

    @Schema(description = "Timestamp when the quote was created (ISO 8601)", example = "2024-03-01T10:15:30Z")
    private Instant createdAt;

    protected QuoteResponse() {}

    public static QuoteResponse from(Quote quote) {
        QuoteResponse dto = new QuoteResponse();
        dto.id = quote.getId();
        dto.coverageType = quote.getCoverageType();
        dto.price = quote.getPrice();
        dto.provider = ProviderResponse.from(quote.getProvider());
        dto.createdAt = quote.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }

    public String getCoverageType() { return coverageType; }

    public BigDecimal getPrice() { return price; }

    public ProviderResponse getProvider() { return provider; }

    public Instant getCreatedAt() { return createdAt; }
}
