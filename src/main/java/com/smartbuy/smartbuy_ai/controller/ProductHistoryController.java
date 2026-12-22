package com.smartbuy.smartbuy_ai.controller;

import org.springframework.cache.annotation.Cacheable;
import com.smartbuy.smartbuy_ai.repository.PriceHistoryRepository;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
public class ProductHistoryController {

    private final PriceHistoryRepository priceHistoryRepository;

    public ProductHistoryController(PriceHistoryRepository priceHistoryRepository) {
        this.priceHistoryRepository = priceHistoryRepository;
    }

    @Cacheable(value = "productHistory", key = "#productId + ':' + #days")
    @GetMapping("/{productId}/history")
    public Map<String, Object>  getPriceHistory(
            @PathVariable String productId,
            @RequestParam(defaultValue = "30") int days) {

        List  points = priceHistoryRepository.findHistoryByProductId(productId, days);
        Map<String, Object> stats = priceHistoryRepository.findStatsByProductId(productId, days);

        return Map.of(
                "productId", productId,
                "windowDays", days,
                "stats", stats,
                "history", points);
    }
}