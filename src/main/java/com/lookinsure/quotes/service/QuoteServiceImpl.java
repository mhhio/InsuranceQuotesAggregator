package com.lookinsure.quotes.service;

import com.lookinsure.quotes.dto.QuoteRequest;
import com.lookinsure.quotes.dto.QuoteResponse;
import com.lookinsure.quotes.entity.Provider;
import com.lookinsure.quotes.entity.Quote;
import com.lookinsure.quotes.exception.ProviderNotFoundException;
import com.lookinsure.quotes.exception.QuoteNotFoundException;
import com.lookinsure.quotes.repository.ProviderRepository;
import com.lookinsure.quotes.repository.QuoteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class QuoteServiceImpl implements QuoteService {

    private final QuoteRepository quoteRepository;
    private final ProviderRepository providerRepository;

    public QuoteServiceImpl(QuoteRepository quoteRepository, ProviderRepository providerRepository) {
        this.quoteRepository = quoteRepository;
        this.providerRepository = providerRepository;
    }

    @Override
    public QuoteResponse create(QuoteRequest request) {
        Provider provider = findProvider(request.getProviderId());
        Quote quote = new Quote(request.getCoverageType(), request.getPrice(), provider);
        return QuoteResponse.from(quoteRepository.save(quote));
    }

    @Override
    @Transactional(readOnly = true)
    public QuoteResponse getById(Long id) {
        return QuoteResponse.from(findQuote(id));
    }

    @Override
    public QuoteResponse update(Long id, QuoteRequest request) {
        Quote quote = findQuote(id);
        Provider provider = findProvider(request.getProviderId());
        quote.setCoverageType(request.getCoverageType());
        quote.setPrice(request.getPrice());
        quote.setProvider(provider);
        return QuoteResponse.from(quoteRepository.save(quote));
    }

    @Override
    public void delete(Long id) {
        if (!quoteRepository.existsById(id)) {
            throw new QuoteNotFoundException(id);
        }
        quoteRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<QuoteResponse> listAll(String coverageType, Pageable pageable) {
        if (coverageType != null && !coverageType.isBlank()) {
            return quoteRepository.findAllByCoverageType(coverageType, pageable)
                    .map(QuoteResponse::from);
        }
        return quoteRepository.findAll(pageable).map(QuoteResponse::from);
    }

    private Quote findQuote(Long id) {
        return quoteRepository.findById(id).orElseThrow(() -> new QuoteNotFoundException(id));
    }

    private Provider findProvider(Long id) {
        return providerRepository.findById(id).orElseThrow(() -> new ProviderNotFoundException(id));
    }
}
