package com.lookinsure.quotes.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lookinsure.quotes.dto.*;
import com.lookinsure.quotes.entity.Quote;
import com.lookinsure.quotes.exception.ProviderNotFoundException;
import com.lookinsure.quotes.exception.QuoteNotFoundException;
import com.lookinsure.quotes.service.QuoteService;
import org.springframework.test.util.ReflectionTestUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class QuoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private QuoteService quoteService;

    // ── POST /quotes ──────────────────────────────────────────────────────────

    @Test
    void createQuote_returns201_withValidRequest() throws Exception {
        when(quoteService.create(any())).thenReturn(quoteResponse(1L, "Car", "1200.00"));

        mockMvc.perform(post("/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Car", "1200.00", 1L)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.coverageType").value("Car"))
                .andExpect(jsonPath("$.price").value(1200.00));
    }

    @Test
    void createQuote_returns400_whenCoverageTypeIsBlank() throws Exception {
        mockMvc.perform(post("/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("", "1200.00", 1L)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"));
    }

    @Test
    void createQuote_returns400_whenPriceIsNegative() throws Exception {
        mockMvc.perform(post("/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Car", "-10.00", 1L)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"));
    }

    @Test
    void createQuote_returns404_whenProviderNotFound() throws Exception {
        when(quoteService.create(any())).thenThrow(new ProviderNotFoundException(99L));

        mockMvc.perform(post("/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Car", "1200.00", 99L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Provider not found"));
    }

    // ── GET /quotes/{id} ──────────────────────────────────────────────────────

    @Test
    void getById_returns200_whenFound() throws Exception {
        when(quoteService.getById(1L)).thenReturn(quoteResponse(1L, "Car", "1200.00"));

        mockMvc.perform(get("/quotes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.provider.name").value("Dubai National Insurance"));
    }

    @Test
    void getById_returns404_whenNotFound() throws Exception {
        when(quoteService.getById(99L)).thenThrow(new QuoteNotFoundException(99L));

        mockMvc.perform(get("/quotes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("99")));
    }

    // ── PUT /quotes/{id} ──────────────────────────────────────────────────────

    @Test
    void updateQuote_returns200_withValidRequest() throws Exception {
        when(quoteService.update(eq(1L), any())).thenReturn(quoteResponse(1L, "Health", "900.00"));

        mockMvc.perform(put("/quotes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Health", "900.00", 2L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coverageType").value("Health"))
                .andExpect(jsonPath("$.price").value(900.00));
    }

    @Test
    void updateQuote_returns404_whenNotFound() throws Exception {
        when(quoteService.update(eq(99L), any())).thenThrow(new QuoteNotFoundException(99L));

        mockMvc.perform(put("/quotes/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Car", "500.00", 1L)))
                .andExpect(status().isNotFound());
    }

    // ── DELETE /quotes/{id} ───────────────────────────────────────────────────

    @Test
    void deleteQuote_returns204_whenFound() throws Exception {
        doNothing().when(quoteService).delete(1L);

        mockMvc.perform(delete("/quotes/1"))
                .andExpect(status().isNoContent());

        verify(quoteService).delete(1L);
    }

    @Test
    void deleteQuote_returns404_whenNotFound() throws Exception {
        doThrow(new QuoteNotFoundException(99L)).when(quoteService).delete(99L);

        mockMvc.perform(delete("/quotes/99"))
                .andExpect(status().isNotFound());
    }

    // ── GET /quotes ───────────────────────────────────────────────────────────

    @Test
    void listQuotes_returns200_withPagedResults() throws Exception {
        when(quoteService.listAll(any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(quoteResponse(1L, "Car", "1200.00"))));

        mockMvc.perform(get("/quotes").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].coverageType").value("Car"));
    }

    // ── GET /quotes/aggregate ─────────────────────────────────────────────────

    @Test
    void aggregate_returns200_withBestAndSortedQuotes() throws Exception {
        BestQuoteItem best = bestQuoteItem("Car", "900.00", "Gulf Insurance");
        AggregateResponse agg = new AggregateResponse(
                List.of(best),
                List.of(quoteResponse(1L, "Car", "900.00"))
        );
        when(quoteService.aggregate()).thenReturn(agg);

        mockMvc.perform(get("/quotes/aggregate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bestByPrice", hasSize(1)))
                .andExpect(jsonPath("$.bestByPrice[0].coverageType").value("Car"))
                .andExpect(jsonPath("$.bestByPrice[0].lowestPrice").value(900.00))
                .andExpect(jsonPath("$.allSortedByPrice", hasSize(1)));
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private String requestJson(String coverageType, String price, Long providerId) throws Exception {
        return objectMapper.writeValueAsString(
                new java.util.HashMap<>() {{
                    put("coverageType", coverageType);
                    put("price", new BigDecimal(price));
                    put("providerId", providerId);
                }}
        );
    }

    private QuoteResponse quoteResponse(Long id, String coverageType, String price) {
        Quote q = new Quote(coverageType, new BigDecimal(price),
                new com.lookinsure.quotes.entity.Provider("Dubai National Insurance", "contact@dni.ae"));
        ReflectionTestUtils.setField(q, "id", id);
        return QuoteResponse.from(q);
    }

    private ProviderResponse providerResponse() {
        return ProviderResponse.from(
                new com.lookinsure.quotes.entity.Provider("Dubai National Insurance", "contact@dni.ae"));
    }

    private BestQuoteItem bestQuoteItem(String coverageType, String price, String providerName) {
        Quote q = new Quote(coverageType, new BigDecimal(price),
                new com.lookinsure.quotes.entity.Provider(providerName, "info@provider.ae"));
        return BestQuoteItem.from(q);
    }
}
