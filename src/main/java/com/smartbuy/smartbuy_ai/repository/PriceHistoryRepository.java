package com.smartbuy.smartbuy_ai.repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PriceHistoryRepository {

    private final JdbcTemplate jdbcTemplate;

    public PriceHistoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void recordPrice(String productId, String merchantName, BigDecimal price, String currency) {
        String sql = """
                INSERT INTO price_history (recorded_at, product_id, merchant_name, price, currency)
                VALUES (?, ?, ?, ?, ?)
                """;
        jdbcTemplate.update(
                sql,
                Timestamp.from(Instant.now()),
                productId,
                merchantName,
                price,
                currency != null ? currency : "INR");
    }
}