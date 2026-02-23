package com.lookinsure.quotes.controller;

import com.lookinsure.quotes.dto.AggregateResponse;
import com.lookinsure.quotes.dto.QuoteRequest;
import com.lookinsure.quotes.dto.QuoteResponse;
import com.lookinsure.quotes.exception.ErrorResponse;
import com.lookinsure.quotes.service.QuoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Quotes", description = "CRUD operations and aggregation for insurance quotes")
@RestController
@RequestMapping("/quotes")
public class QuoteController {

    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @Operation(summary = "Create a quote", description = "Persists a new insurance quote for the given provider.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Quote created",
                content = @Content(schema = @Schema(implementation = QuoteResponse.class))),
        @ApiResponse(responseCode = "400", description = "Validation error",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Provider not found",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuoteResponse create(@Valid @RequestBody QuoteRequest request) {
        return quoteService.create(request);
    }

    @Operation(summary = "Best quote per coverage type",
               description = "Returns the lowest-priced quote for each coverage type, plus all quotes sorted by price ascending. Result is cached.")
    @ApiResponse(responseCode = "200", description = "Aggregation result",
            content = @Content(schema = @Schema(implementation = AggregateResponse.class)))
    @GetMapping("/aggregate")
    public AggregateResponse aggregate() {
        return quoteService.aggregate();
    }

    @Operation(summary = "Get quote by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Quote found",
                content = @Content(schema = @Schema(implementation = QuoteResponse.class))),
        @ApiResponse(responseCode = "404", description = "Quote not found",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public QuoteResponse getById(
            @Parameter(description = "Quote ID", example = "1") @PathVariable Long id) {
        return quoteService.getById(id);
    }

    @Operation(summary = "Update a quote", description = "Replaces coverage type, price, and provider for an existing quote.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Quote updated",
                content = @Content(schema = @Schema(implementation = QuoteResponse.class))),
        @ApiResponse(responseCode = "400", description = "Validation error",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Quote or provider not found",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public QuoteResponse update(
            @Parameter(description = "Quote ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody QuoteRequest request) {
        return quoteService.update(id, request);
    }

    @Operation(summary = "Delete a quote")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Quote deleted"),
        @ApiResponse(responseCode = "404", description = "Quote not found",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @Parameter(description = "Quote ID", example = "1") @PathVariable Long id) {
        quoteService.delete(id);
    }

    @Operation(summary = "List all quotes (paginated)",
               description = "Returns a paginated list of quotes. Optionally filter by coverage type.")
    @ApiResponse(responseCode = "200", description = "Paginated quote list",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE))
    @GetMapping
    public Page<QuoteResponse> listAll(
            @Parameter(description = "Filter by coverage type, e.g. Car, Health, Life", example = "Car")
            @RequestParam(required = false) String coverageType,
            @PageableDefault(size = 20, sort = "price") Pageable pageable) {
        return quoteService.listAll(coverageType, pageable);
    }
}
