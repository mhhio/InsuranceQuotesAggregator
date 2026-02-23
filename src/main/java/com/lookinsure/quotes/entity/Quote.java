package com.lookinsure.quotes.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
    name = "quote",
    indexes = {
        @Index(name = "idx_quote_provider_id",    columnList = "provider_id"),
        @Index(name = "idx_quote_coverage_price", columnList = "coverage_type, price")
    }
)
public class Quote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "coverage_type", nullable = false)
    private String coverageType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_id", nullable = false)
    private Provider provider;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Quote() {}

    public Quote(String coverageType, BigDecimal price, Provider provider) {
        this.coverageType = coverageType;
        this.price = price;
        this.provider = provider;
    }

    public Long getId() { return id; }

    public String getCoverageType() { return coverageType; }

    public void setCoverageType(String coverageType) { this.coverageType = coverageType; }

    public BigDecimal getPrice() { return price; }

    public void setPrice(BigDecimal price) { this.price = price; }

    public Provider getProvider() { return provider; }

    public void setProvider(Provider provider) { this.provider = provider; }

    public Instant getCreatedAt() { return createdAt; }
}
