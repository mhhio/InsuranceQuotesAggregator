package com.lookinsure.quotes.dto;

import com.lookinsure.quotes.entity.Quote;

import java.math.BigDecimal;

public class BestQuoteItem {

    private Long quoteId;
    private String coverageType;
    private BigDecimal lowestPrice;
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
