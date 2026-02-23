package com.lookinsure.quotes.config;

import com.lookinsure.quotes.entity.Provider;
import com.lookinsure.quotes.repository.ProviderRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LogManager.getLogger(DataSeeder.class);

    private final ProviderRepository providerRepository;

    public DataSeeder(ProviderRepository providerRepository) {
        this.providerRepository = providerRepository;
    }

    @Override
    public void run(String... args) {
        if (providerRepository.count() > 0) {
            log.info("Providers already seeded, skipping.");
            return;
        }

        List<Provider> providers = List.of(
            new Provider("Dubai National Insurance",  "contact@dni.ae"),
            new Provider("Gulf Insurance",            "info@gulfins.ae"),
            new Provider("Orient Insurance",          "support@orientins.ae")
        );

        providerRepository.saveAll(providers);
        log.info("Seeded {} insurance providers.", providers.size());
    }
}
