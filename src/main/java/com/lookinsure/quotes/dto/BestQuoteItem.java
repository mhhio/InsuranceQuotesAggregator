package com.lookinsure.quotes.dto;

import com.lookinsure.quotes.entity.Quote;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "The cheapest quote for a given coverage type")
public class BestQuoteItem {

    @Schema(description = "ID of the cheapest quote", example = "7")
    private Long quoteId;

    @Schema(description = "Coverage type", example = "Health")
    private String coverageType;

    @Schema(description = "Lowest price found for this coverage type", example = "450.00")
    private BigDecimal lowestPrice;

    @Schema(description = "Name of the provider offering the lowest price", example = "Gulf Insurance")
    private String providerName;

    protected BestQuoteItem() {}

    public static BestQuoteItem from(Quote quote) {
        BestQuoteItem item = new BestQuoteItem();
        item.quoteId = quote.getId();
        item.coverageType = quote.getCoverageType();
        item.lowestPrice = quote.getPrice();
        item.providerName = quote.getProvider().getName();
        return item;
    }

    public Long getQuoteId() { return quoteId; }

    public String getCoverageType() { return coverageType; }

    public BigDecimal getLowestPrice() { return lowestPrice; }

    public String getProviderName() { return providerName; }
}
