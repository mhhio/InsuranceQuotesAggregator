package com.lookinsure.quotes.controller;

import com.lookinsure.quotes.dto.AggregateResponse;
import com.lookinsure.quotes.dto.QuoteRequest;
import com.lookinsure.quotes.dto.QuoteResponse;
import com.lookinsure.quotes.service.QuoteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/quotes")
public class QuoteController {

    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuoteResponse create(@Valid @RequestBody QuoteRequest request) {
        return quoteService.create(request);
    }

    @GetMapping("/aggregate")
    public AggregateResponse aggregate() {
        return quoteService.aggregate();
    }

    @GetMapping("/{id}")
    public QuoteResponse getById(@PathVariable Long id) {
        return quoteService.getById(id);
    }

    @PutMapping("/{id}")
    public QuoteResponse update(@PathVariable Long id, @Valid @RequestBody QuoteRequest request) {
        return quoteService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        quoteService.delete(id);
    }

    @GetMapping
    public Page<QuoteResponse> listAll(
            @RequestParam(required = false) String coverageType,
            @PageableDefault(size = 20, sort = "price") Pageable pageable) {
        return quoteService.listAll(coverageType, pageable);
    }
}
