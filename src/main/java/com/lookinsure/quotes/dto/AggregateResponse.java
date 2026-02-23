package com.lookinsure.quotes.dto;

import java.util.List;

public class AggregateResponse {

    private List<BestQuoteItem> bestByPrice;
    private List<QuoteResponse> allSortedByPrice;

    protected AggregateResponse() {}

    public AggregateResponse(List<BestQuoteItem> bestByPrice, List<QuoteResponse> allSortedByPrice) {
        this.bestByPrice = bestByPrice;
        this.allSortedByPrice = allSortedByPrice;
    }

    public List<BestQuoteItem> getBestByPrice() { return bestByPrice; }

    public List<QuoteResponse> getAllSortedByPrice() { return allSortedByPrice; }
}
