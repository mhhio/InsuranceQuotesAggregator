package com.lookinsure.quotes.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Aggregation result: lowest-priced quote per coverage type plus all quotes sorted by price")
public class AggregateResponse {

    @Schema(description = "One entry per coverage type showing the cheapest available quote")
    private List<BestQuoteItem> bestByPrice;

    @Schema(description = "All quotes ordered by price ascending")
    private List<QuoteResponse> allSortedByPrice;

    protected AggregateResponse() {}

    public AggregateResponse(List<BestQuoteItem> bestByPrice, List<QuoteResponse> allSortedByPrice) {
        this.bestByPrice = bestByPrice;
        this.allSortedByPrice = allSortedByPrice;
    }

    public List<BestQuoteItem> getBestByPrice() { return bestByPrice; }

    public List<QuoteResponse> getAllSortedByPrice() { return allSortedByPrice; }
}
