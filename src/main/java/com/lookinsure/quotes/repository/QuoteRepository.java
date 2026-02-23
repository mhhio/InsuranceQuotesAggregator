package com.lookinsure.quotes.repository;

import com.lookinsure.quotes.entity.Quote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    Page<Quote> findAllByCoverageType(String coverageType, Pageable pageable);

    // Best (lowest-priced) quote per coverage type — DB-side GROUP BY subquery
    @Query("SELECT q FROM Quote q WHERE q.price = " +
           "(SELECT MIN(q2.price) FROM Quote q2 WHERE q2.coverageType = q.coverageType) " +
           "ORDER BY q.coverageType ASC, q.price ASC")
    List<Quote> findBestQuotePerCoverageType();

    // Full list sorted by price ascending for the aggregate view
    List<Quote> findAllByOrderByPriceAsc();
}
