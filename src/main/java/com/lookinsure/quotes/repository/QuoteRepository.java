package com.lookinsure.quotes.repository;

import com.lookinsure.quotes.entity.Quote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    Page<Quote> findAllByCoverageType(String coverageType, Pageable pageable);
}
