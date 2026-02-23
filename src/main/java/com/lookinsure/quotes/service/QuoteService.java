package com.lookinsure.quotes.service;

import com.lookinsure.quotes.dto.AggregateResponse;
import com.lookinsure.quotes.dto.QuoteRequest;
import com.lookinsure.quotes.dto.QuoteResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface QuoteService {

    QuoteResponse create(QuoteRequest request);

    QuoteResponse getById(Long id);

    QuoteResponse update(Long id, QuoteRequest request);

    void delete(Long id);

    Page<QuoteResponse> listAll(String coverageType, Pageable pageable);

    AggregateResponse aggregate();
}
