package com.lookinsure.quotes.dto;

import com.lookinsure.quotes.entity.Quote;

import java.math.BigDecimal;
import java.time.Instant;

public class QuoteResponse {

    private Long id;
    private String coverageType;
    private BigDecimal price;
    private ProviderResponse provider;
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
