package com.smartbuy.smartbuy_ai.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "purchasing_automations")
public class PurchasingAutomation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, length = 100)
    private String userId;

    @Column(name = "user_email", nullable = false, length = 255)
    private String userEmail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "target_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal targetPrice;

    @Column(name = "auto_buy_enabled")
    private Boolean autoBuyEnabled = Boolean.FALSE;

    @Column(name = "restock_radar_enabled")
    private Boolean restockRadarEnabled = Boolean.TRUE;

    @Column(name = "encrypted_payment_token", length = 512)
    private String encryptedPaymentToken;

    @Column(length = 30)
    private String status = "ACTIVE";

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    public PurchasingAutomation() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public BigDecimal getTargetPrice() {
        return targetPrice;
    }

    public void setTargetPrice(BigDecimal targetPrice) {
        this.targetPrice = targetPrice;
    }

    public Boolean getAutoBuyEnabled() {
        return autoBuyEnabled;
    }

    public void setAutoBuyEnabled(Boolean autoBuyEnabled) {
        this.autoBuyEnabled = autoBuyEnabled;
    }

    public Boolean getRestockRadarEnabled() {
        return restockRadarEnabled;
    }

    public void setRestockRadarEnabled(Boolean restockRadarEnabled) {
        this.restockRadarEnabled = restockRadarEnabled;
    }

    public String getEncryptedPaymentToken() {
        return encryptedPaymentToken;
    }

    public void setEncryptedPaymentToken(String encryptedPaymentToken) {
        this.encryptedPaymentToken = encryptedPaymentToken;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}