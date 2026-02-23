package com.lookinsure.quotes.config;

import org.cache2k.extra.spring.SpringCache2kCacheManager;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.concurrent.TimeUnit;

@Configuration
@Profile("dev")
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        return new SpringCache2kCacheManager()
                .addCaches(
                        b -> b.name("quote")
                              .expireAfterWrite(10, TimeUnit.MINUTES)
                              .entryCapacity(1000),
                        b -> b.name("aggregate")
                              .expireAfterWrite(5, TimeUnit.MINUTES)
                              .entryCapacity(10)
                );
    }
}
