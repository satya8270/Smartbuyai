package com.smartbuy.smartbuy_ai.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "buyer_intelligence_reports")
public class BuyerIntelligenceReport {

    @Id
    @Column(name = "product_id", length = 64)
    private String productId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(name = "authenticity_score")
    private Integer authenticityScore;

    @Column(name = "buyer_profitability_score")
    private Integer buyerProfitabilityScore;

    @Column(name = "return_friendliness_score")
    private Integer returnFriendlinessScore;

    @Column(name = "price_verdict", length = 30)
    private String priceVerdict;

    @Column(name = "aspect_breakdown_json", nullable = false, columnDefinition = "JSONB")
    private String aspectBreakdownJson;

    @Column(name = "detected_anomalies_json", columnDefinition = "JSONB")
    private String detectedAnomaliesJson;

    @Column(name = "analyzed_at")
    private Instant analyzedAt = Instant.now();

    public BuyerIntelligenceReport() {
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Integer getAuthenticityScore() {
        return authenticityScore;
    }

    public void setAuthenticityScore(Integer authenticityScore) {
        this.authenticityScore = authenticityScore;
    }

    public Integer getBuyerProfitabilityScore() {
        return buyerProfitabilityScore;
    }

    public void setBuyerProfitabilityScore(Integer buyerProfitabilityScore) {
        this.buyerProfitabilityScore = buyerProfitabilityScore;
    }

    public Integer getReturnFriendlinessScore() {
        return returnFriendlinessScore;
    }

    public void setReturnFriendlinessScore(Integer returnFriendlinessScore) {
        this.returnFriendlinessScore = returnFriendlinessScore;
    }

    public String getPriceVerdict() {
        return priceVerdict;
    }

    public void setPriceVerdict(String priceVerdict) {
        this.priceVerdict = priceVerdict;
    }

    public String getAspectBreakdownJson() {
        return aspectBreakdownJson;
    }

    public void setAspectBreakdownJson(String aspectBreakdownJson) {
        this.aspectBreakdownJson = aspectBreakdownJson;
    }

    public String getDetectedAnomaliesJson() {
        return detectedAnomaliesJson;
    }

    public void setDetectedAnomaliesJson(String detectedAnomaliesJson) {
        this.detectedAnomaliesJson = detectedAnomaliesJson;
    }

    public Instant getAnalyzedAt() {
        return analyzedAt;
    }

    public void setAnalyzedAt(Instant analyzedAt) {
        this.analyzedAt = analyzedAt;
    }
}