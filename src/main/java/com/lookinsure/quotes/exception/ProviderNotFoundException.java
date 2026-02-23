package com.lookinsure.quotes.exception;

public class ProviderNotFoundException extends RuntimeException {

    public ProviderNotFoundException(Long id) {
        super("No provider found with id: " + id);
    }
}
