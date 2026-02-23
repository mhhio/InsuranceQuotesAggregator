package com.lookinsure.quotes.dto;

import com.lookinsure.quotes.entity.Provider;

public class ProviderResponse {

    private Long id;
    private String name;

    protected ProviderResponse() {}

    public static ProviderResponse from(Provider provider) {
        ProviderResponse dto = new ProviderResponse();
        dto.id = provider.getId();
        dto.name = provider.getName();
        return dto;
    }

    public Long getId() { return id; }

    public String getName() { return name; }
}
