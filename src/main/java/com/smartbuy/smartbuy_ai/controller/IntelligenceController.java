package com.smartbuy.smartbuy_ai.controller;

import com.smartbuy.smartbuy_ai.model.BuyerIntelligenceReport;
import com.smartbuy.smartbuy_ai.service.ReviewIntelligenceService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/intelligence")
public class IntelligenceController {

    private final ReviewIntelligenceService intelligenceService;

    public IntelligenceController(ReviewIntelligenceService intelligenceService) {
        this.intelligenceService = intelligenceService;
    }

    public record AnalyzeRequest(List<String> reviews) {
    }

    @PostMapping("/{productId}/analyze")
    public ResponseEntity analyze(
            @PathVariable String productId,
            @RequestBody(required = false) AnalyzeRequest request) {

        List<String> reviews = request != null ? request.reviews() : List.of();
        BuyerIntelligenceReport report = intelligenceService.analyzeReviews(productId, reviews);

        return ResponseEntity.ok(Map.of(
                "productId", report.getProductId(),
                "authenticityScore", report.getAuthenticityScore(),
                "buyerProfitabilityScore", report.getBuyerProfitabilityScore(),
                "returnFriendlinessScore", report.getReturnFriendlinessScore(),
                "priceVerdict", report.getPriceVerdict(),
                "aspectBreakdownJson", report.getAspectBreakdownJson(),
                "detectedAnomaliesJson", report.getDetectedAnomaliesJson(),
                "analyzedAt", report.getAnalyzedAt().toString()));
    }
}