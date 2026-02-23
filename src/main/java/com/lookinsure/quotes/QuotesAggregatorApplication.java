package com.lookinsure.quotes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableCaching
@EnableFeignClients
public class QuotesAggregatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuotesAggregatorApplication.class, args);
    }
}
