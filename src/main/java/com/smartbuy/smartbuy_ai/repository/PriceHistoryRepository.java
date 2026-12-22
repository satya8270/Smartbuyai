package com.smartbuy.smartbuy_ai.repository;
import java.util.List;
import java.util.Map;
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
    
    
    public List  findHistoryByProductId(String productId, int days) {
        String sql = """
                SELECT recorded_at, merchant_name, price, currency
                FROM price_history
                WHERE product_id = ?
                  AND recorded_at >= NOW() - (? || ' days')::INTERVAL
                ORDER BY recorded_at ASC
                """;
        return jdbcTemplate.queryForList(sql, productId, days);
    }

    public Map<String, Object> findStatsByProductId(String productId, int days) {
        String sql = """
                SELECT
                    COUNT(*) AS sample_count,
                    MIN(price) AS min_price,
                    MAX(price) AS max_price,
                    ROUND(AVG(price), 2) AS avg_price
                FROM price_history
                WHERE product_id = ?
                  AND recorded_at >= NOW() - (? || ' days')::INTERVAL
                """;
        return jdbcTemplate.queryForMap(sql, productId, days);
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