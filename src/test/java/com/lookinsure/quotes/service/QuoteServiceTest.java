package com.lookinsure.quotes.service;

import com.lookinsure.quotes.dto.AggregateResponse;
import com.lookinsure.quotes.dto.QuoteRequest;
import com.lookinsure.quotes.dto.QuoteResponse;
import com.lookinsure.quotes.entity.Provider;
import com.lookinsure.quotes.entity.Quote;
import com.lookinsure.quotes.exception.ProviderNotFoundException;
import com.lookinsure.quotes.exception.QuoteNotFoundException;
import com.lookinsure.quotes.repository.ProviderRepository;
import com.lookinsure.quotes.repository.QuoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuoteServiceTest {

    @Mock
    private QuoteRepository quoteRepository;

    @Mock
    private ProviderRepository providerRepository;

    @InjectMocks
    private QuoteServiceImpl quoteService;

    private Provider provider;
    private Quote quote;

    @BeforeEach
    void setUp() {
        provider = new Provider("Dubai National Insurance", "contact@dni.ae");
        quote    = new Quote("Car", new BigDecimal("1200.00"), provider);
    }

    // ── create ────────────────────────────────────────────────────────────────

    @Test
    void create_savesAndReturnsQuote() {
        QuoteRequest request = request("Car", "1200.00", 1L);
        when(providerRepository.findById(1L)).thenReturn(Optional.of(provider));
        when(quoteRepository.save(any(Quote.class))).thenReturn(quote);

        QuoteResponse response = quoteService.create(request);

        assertThat(response.getCoverageType()).isEqualTo("Car");
        assertThat(response.getPrice()).isEqualByComparingTo("1200.00");
        verify(quoteRepository).save(any(Quote.class));
    }

    @Test
    void create_throwsProviderNotFoundException_whenProviderMissing() {
        when(providerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quoteService.create(request("Car", "1200.00", 99L)))
                .isInstanceOf(ProviderNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ── getById ───────────────────────────────────────────────────────────────

    @Test
    void getById_returnsQuote_whenFound() {
        when(quoteRepository.findById(1L)).thenReturn(Optional.of(quote));

        QuoteResponse response = quoteService.getById(1L);

        assertThat(response.getCoverageType()).isEqualTo("Car");
        assertThat(response.getProvider().getName()).isEqualTo("Dubai National Insurance");
    }

    @Test
    void getById_throwsQuoteNotFoundException_whenMissing() {
        when(quoteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quoteService.getById(99L))
                .isInstanceOf(QuoteNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ── update ────────────────────────────────────────────────────────────────

    @Test
    void update_changesFieldsAndReturnsUpdatedQuote() {
        Provider newProvider = new Provider("Gulf Insurance", "info@gulf.ae");
        Quote    updated     = new Quote("Health", new BigDecimal("900.00"), newProvider);
        QuoteRequest request  = request("Health", "900.00", 2L);

        when(quoteRepository.findById(1L)).thenReturn(Optional.of(quote));
        when(providerRepository.findById(2L)).thenReturn(Optional.of(newProvider));
        when(quoteRepository.save(any(Quote.class))).thenReturn(updated);

        QuoteResponse response = quoteService.update(1L, request);

        assertThat(response.getCoverageType()).isEqualTo("Health");
        assertThat(response.getPrice()).isEqualByComparingTo("900.00");
    }

    @Test
    void update_throwsQuoteNotFoundException_whenQuoteMissing() {
        when(quoteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quoteService.update(99L, request("Car", "100.00", 1L)))
                .isInstanceOf(QuoteNotFoundException.class);
    }

    @Test
    void update_throwsProviderNotFoundException_whenProviderMissing() {
        when(quoteRepository.findById(1L)).thenReturn(Optional.of(quote));
        when(providerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quoteService.update(1L, request("Car", "100.00", 99L)))
                .isInstanceOf(ProviderNotFoundException.class);
    }

    // ── delete ────────────────────────────────────────────────────────────────

    @Test
    void delete_removesQuote_whenFound() {
        when(quoteRepository.existsById(1L)).thenReturn(true);

        quoteService.delete(1L);

        verify(quoteRepository).deleteById(1L);
    }

    @Test
    void delete_throwsQuoteNotFoundException_whenMissing() {
        when(quoteRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> quoteService.delete(99L))
                .isInstanceOf(QuoteNotFoundException.class);
        verify(quoteRepository, never()).deleteById(any());
    }

    // ── listAll ───────────────────────────────────────────────────────────────

    @Test
    void listAll_returnsPagedResults_withoutFilter() {
        Pageable pageable = PageRequest.of(0, 10);
        when(quoteRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(quote)));

        Page<QuoteResponse> page = quoteService.listAll(null, pageable);

        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    void listAll_filtersByCoverageType_whenProvided() {
        Pageable pageable = PageRequest.of(0, 10);
        when(quoteRepository.findAllByCoverageType("Car", pageable))
                .thenReturn(new PageImpl<>(List.of(quote)));

        Page<QuoteResponse> page = quoteService.listAll("Car", pageable);

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).getCoverageType()).isEqualTo("Car");
    }

    // ── aggregate ─────────────────────────────────────────────────────────────

    @Test
    void aggregate_returnsBestAndSortedLists() {
        Provider p2    = new Provider("Gulf Insurance", "info@gulf.ae");
        Quote cheaper  = new Quote("Car", new BigDecimal("900.00"), p2);

        when(quoteRepository.findBestQuotePerCoverageType()).thenReturn(List.of(cheaper));
        when(quoteRepository.findAllByOrderByPriceAsc()).thenReturn(List.of(cheaper, quote));

        AggregateResponse response = quoteService.aggregate();

        assertThat(response.getBestByPrice()).hasSize(1);
        assertThat(response.getBestByPrice().get(0).getLowestPrice())
                .isEqualByComparingTo("900.00");
        assertThat(response.getAllSortedByPrice()).hasSize(2);
        assertThat(response.getAllSortedByPrice().get(0).getPrice())
                .isLessThan(response.getAllSortedByPrice().get(1).getPrice());
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private QuoteRequest request(String coverageType, String price, Long providerId) {
        QuoteRequest r = new QuoteRequest();
        r.setCoverageType(coverageType);
        r.setPrice(new BigDecimal(price));
        r.setProviderId(providerId);
        return r;
    }
}
