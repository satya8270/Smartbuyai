package com.smartbuy.smartbuy_ai.controller;

import com.smartbuy.smartbuy_ai.model.PlatformListing;
import com.smartbuy.smartbuy_ai.service.MultiPlatformIngestionService;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ingestion")
public class IngestionController {

    private final MultiPlatformIngestionService ingestionService;

    public IngestionController(MultiPlatformIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    public record IngestRequest(
            String productId,
            String url,
            String sku,
            BigDecimal fallbackPrice,
            BigDecimal shippingCost,
            BigDecimal estimatedTax) {
    }

    @PostMapping
    public ResponseEntity ingest(@RequestBody IngestRequest request) {
        PlatformListing saved = ingestionService.ingestListing(
                request.productId(),
                request.url(),
                request.sku(),
                request.fallbackPrice(),
                request.shippingCost(),
                request.estimatedTax());

        return ResponseEntity.ok(Map.of(
                "listingId", saved.getId(),
                "productId", saved.getProduct().getId(),
                "merchant", saved.getMerchantName(),
                "affiliateUrl", saved.getProductUrl(),
                "currentPrice", saved.getCurrentPrice(),
                "totalCostOfOwnership", saved.totalCostOfOwnership(),
                "currency", saved.getCurrency()));
    }
}