package com.lookinsure.quotes.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Insurance Quotes Aggregator API",
                version = "1.0.0",
                description = "REST API for storing, retrieving, and aggregating insurance quotes from multiple providers.",
                contact = @Contact(name = "Lookinsure", email = "dev@lookinsure.com")
        ),
        servers = @Server(url = "/", description = "Default server")
)
public class OpenApiConfig {}
