package com.lookinsure.quotes.exception;

public class QuoteNotFoundException extends RuntimeException {

    public QuoteNotFoundException(Long id) {
        super("No quote found with id: " + id);
    }
}
