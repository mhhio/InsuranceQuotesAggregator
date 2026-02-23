package com.lookinsure.quotes.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Standard error body returned on 4xx / 5xx responses")
public class ErrorResponse {

    @Schema(description = "HTTP status code", example = "404")
    private int status;

    @Schema(description = "Short error label", example = "Quote not found")
    private String error;

    @Schema(description = "Detailed error message", example = "Quote with id 99 not found")
    private String message;

    @Schema(description = "Timestamp when the error occurred (ISO 8601)", example = "2024-03-01T10:15:30Z")
    private Instant timestamp;

    public ErrorResponse(int status, String error, String message) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = Instant.now();
    }

    public int getStatus() { return status; }

    public String getError() { return error; }

    public String getMessage() { return message; }

    public Instant getTimestamp() { return timestamp; }
}
