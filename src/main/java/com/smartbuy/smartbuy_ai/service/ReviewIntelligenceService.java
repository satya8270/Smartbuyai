package com.smartbuy.smartbuy_ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartbuy.smartbuy_ai.model.BuyerIntelligenceReport;
import com.smartbuy.smartbuy_ai.model.PlatformListing;
import com.smartbuy.smartbuy_ai.model.Product;
import com.smartbuy.smartbuy_ai.repository.BuyerIntelligenceRepository;
import com.smartbuy.smartbuy_ai.repository.PlatformListingRepository;
import com.smartbuy.smartbuy_ai.repository.ProductRepository;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewIntelligenceService {

    private final ChatClient chatClient;
    private final ProductRepository productRepository;
    private final PlatformListingRepository listingRepository;
    private final BuyerIntelligenceRepository reportRepository;
    private final ObjectMapper objectMapper;

    public ReviewIntelligenceService(
            ChatClient.Builder chatClientBuilder,
            ProductRepository productRepository,
            PlatformListingRepository listingRepository,
            BuyerIntelligenceRepository reportRepository,
            ObjectMapper objectMapper) {
        this.chatClient = chatClientBuilder.build();
        this.productRepository = productRepository;
        this.listingRepository = listingRepository;
        this.reportRepository = reportRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public BuyerIntelligenceReport analyzeReviews(String productId, List<String> reviews) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        List<PlatformListing> listings = listingRepository.findByProductId(productId);
        String listingSummary = listings.stream()
                .map(l -> l.getMerchantName() + " | price=" + l.getCurrentPrice()
                        + " | tco=" + l.totalCostOfOwnership()
                        + " | returnDays=" + l.getReturnPolicyDays())
                .collect(Collectors.joining("; "));

        String joinedReviews = (reviews == null || reviews.isEmpty())
                ? "No customer reviews supplied."
                : reviews.stream().limit(25).collect(Collectors.joining("\n- ", "- ", ""));

        String prompt = """
                You are SmartBuy AI, an e-commerce buyer intelligence analyst.
                Analyze the product, current pricing/TCO, and reviews below.
                Return ONLY valid JSON (no markdown fences) matching this exact structure:
                {
                  "authenticityScore": 0-100 integer,
                  "buyerProfitabilityScore": 0-100 integer,
                  "returnFriendlinessScore": 0-100 integer,
                  "priceVerdict": "STRONG_BUY" | "FAIR_DEAL" | "OVERPRICED" | "WAIT",
                  "aspectBreakdown": {
                    "buildQuality": "summary",
                    "valueForMoney": "summary",
                    "performanceOrFit": "summary",
                    "deliveryAndSupport": "summary"
                  },
                  "detectedAnomalies": ["list of suspicious review or pricing signals, or empty array"]
                }

                Product: %s (Brand: %s, Category: %s)
                Listings & TCO: %s
                Reviews:
                %s
                """.formatted(
                product.getCanonicalTitle(),
                product.getBrand(),
                product.getCategory(),
                listingSummary.isBlank() ? "N/A" : listingSummary,
                joinedReviews);

        String rawResponse = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        String cleanedJson = stripMarkdownFences(rawResponse);

        try {
            JsonNode root = objectMapper.readTree(cleanedJson);

            BuyerIntelligenceReport report = reportRepository.findById(productId)
                    .orElseGet(BuyerIntelligenceReport::new);
            report.setProduct(product);
            report.setAuthenticityScore(clampScore(root.path("authenticityScore").asInt(75)));
            report.setBuyerProfitabilityScore(clampScore(root.path("buyerProfitabilityScore").asInt(75)));
            report.setReturnFriendlinessScore(clampScore(root.path("returnFriendlinessScore").asInt(75)));
            report.setPriceVerdict(root.path("priceVerdict").asText("FAIR_DEAL"));
            report.setAspectBreakdownJson(root.path("aspectBreakdown").isMissingNode()
                    ? "{}"
                    : objectMapper.writeValueAsString(root.path("aspectBreakdown")));
            report.setDetectedAnomaliesJson(root.path("detectedAnomalies").isMissingNode()
                    ? "[]"
                    : objectMapper.writeValueAsString(root.path("detectedAnomalies")));
            report.setAnalyzedAt(Instant.now());

            return reportRepository.save(report);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse LLM buyer intelligence response: " + cleanedJson, e);
        }
    }

    private String stripMarkdownFences(String text) {
        if (text == null) {
            return "{}";
        }
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            trimmed = trimmed.replaceFirst("^```[a-zA-Z]*\\s*", "");
            trimmed = trimmed.replaceFirst("\\s*```$", "");
        }
        return trimmed.trim();
    }

    private int clampScore(int value) {
        return Math.max(0, Math.min(100, value));
    }
}