package com.lookinsure.quotes.service;

import com.lookinsure.quotes.dto.AggregateResponse;
import com.lookinsure.quotes.dto.BestQuoteItem;
import com.lookinsure.quotes.dto.QuoteRequest;
import com.lookinsure.quotes.dto.QuoteResponse;
import com.lookinsure.quotes.entity.Provider;
import com.lookinsure.quotes.entity.Quote;
import com.lookinsure.quotes.exception.ProviderNotFoundException;
import com.lookinsure.quotes.exception.QuoteNotFoundException;
import com.lookinsure.quotes.repository.ProviderRepository;
import com.lookinsure.quotes.repository.QuoteRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
    @CacheEvict(value = "aggregate", allEntries = true)
    public QuoteResponse create(QuoteRequest request) {
        Provider provider = findProvider(request.getProviderId());
        Quote quote = new Quote(request.getCoverageType(), request.getPrice(), provider);
        return QuoteResponse.from(quoteRepository.save(quote));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "quote", key = "#id")
    public QuoteResponse getById(Long id) {
        return QuoteResponse.from(findQuote(id));
    }

    @Override
    @Caching(evict = {
        @CacheEvict(value = "quote", key = "#id"),
        @CacheEvict(value = "aggregate", allEntries = true)
    })
    public QuoteResponse update(Long id, QuoteRequest request) {
        Quote quote = findQuote(id);
        Provider provider = findProvider(request.getProviderId());
        quote.setCoverageType(request.getCoverageType());
        quote.setPrice(request.getPrice());
        quote.setProvider(provider);
        return QuoteResponse.from(quoteRepository.save(quote));
    }

    @Override
    @Caching(evict = {
        @CacheEvict(value = "quote", key = "#id"),
        @CacheEvict(value = "aggregate", allEntries = true)
    })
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

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "aggregate", key = "'all'")
    public AggregateResponse aggregate() {
        List<BestQuoteItem> best = quoteRepository.findBestQuotePerCoverageType()
                .stream()
                .map(BestQuoteItem::from)
                .toList();

        List<QuoteResponse> all = quoteRepository.findAllByOrderByPriceAsc()
                .stream()
                .map(QuoteResponse::from)
                .toList();

        return new AggregateResponse(best, all);
    }

    private Quote findQuote(Long id) {
        return quoteRepository.findById(id).orElseThrow(() -> new QuoteNotFoundException(id));
    }

    private Provider findProvider(Long id) {
        return providerRepository.findById(id).orElseThrow(() -> new ProviderNotFoundException(id));
    }
}
