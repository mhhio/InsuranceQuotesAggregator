package com.lookinsure.quotes.dto;

import com.lookinsure.quotes.entity.Provider;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Insurance provider summary")
public class ProviderResponse {

    @Schema(description = "Provider ID", example = "1")
    private Long id;

    @Schema(description = "Provider name", example = "Dubai National Insurance")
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
