package com.smartbuy.smartbuy_ai.service;

import com.smartbuy.smartbuy_ai.model.PlatformListing;
import com.smartbuy.smartbuy_ai.model.Product;
import com.smartbuy.smartbuy_ai.model.PurchasingAutomation;
import com.smartbuy.smartbuy_ai.repository.ProductRepository;
import com.smartbuy.smartbuy_ai.repository.PurchasingAutomationRepository;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PurchasingAutomationService {

    private static final Logger log = LoggerFactory.getLogger(PurchasingAutomationService.class);

    private final PurchasingAutomationRepository automationRepository;
    private final ProductRepository productRepository;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    public PurchasingAutomationService(
            PurchasingAutomationRepository automationRepository,
            ProductRepository productRepository,
            ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.automationRepository = automationRepository;
        this.productRepository = productRepository;
        this.mailSenderProvider = mailSenderProvider;
    }

    @Transactional
    public PurchasingAutomation createRule(
            String userId,
            String userEmail,
            String productId,
            BigDecimal targetPrice,
            boolean autoBuyEnabled,
            boolean restockRadarEnabled,
            String encryptedPaymentToken) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        PurchasingAutomation rule = new PurchasingAutomation();
        rule.setUserId(userId);
        rule.setUserEmail(userEmail);
        rule.setProduct(product);
        rule.setTargetPrice(targetPrice);
        rule.setAutoBuyEnabled(autoBuyEnabled);
        rule.setRestockRadarEnabled(restockRadarEnabled);
        rule.setEncryptedPaymentToken(encryptedPaymentToken);
        rule.setStatus("ACTIVE");

        return automationRepository.save(rule);
    }

    @Transactional
    public int evaluateListingUpdate(PlatformListing listing) {
        if (!Boolean.TRUE.equals(listing.getInStock())) {
            return 0;
        }

        BigDecimal effectivePrice = listing.totalCostOfOwnership();
        List<PurchasingAutomation> matches = automationRepository
                .findByProductIdAndStatusAndTargetPriceGreaterThanEqual(
                        listing.getProduct().getId(), "ACTIVE", effectivePrice);

        for (PurchasingAutomation rule : matches) {
            boolean canAutoBuy = Boolean.TRUE.equals(rule.getAutoBuyEnabled())
                    && rule.getEncryptedPaymentToken() != null
                    && !rule.getEncryptedPaymentToken().isBlank();

            rule.setStatus(canAutoBuy ? "AUTO_PURCHASE_QUEUED" : "ALERT_SENT");
            automationRepository.save(rule);

            sendNotificationEmail(rule, listing, effectivePrice, canAutoBuy);
        }

        return matches.size();
    }

    private void sendNotificationEmail(
            PurchasingAutomation rule,
            PlatformListing listing,
            BigDecimal effectivePrice,
            boolean autoBuyQueued) {

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        String subject = autoBuyQueued
                ? "SmartBuy AI: Auto-Buy Triggered for " + listing.getProduct().getCanonicalTitle()
                : "SmartBuy AI: Price Drop Alert for " + listing.getProduct().getCanonicalTitle();

        String body = """
                Product: %s
                Merchant: %s
                Current TCO: %s %s (Your Target: %s %s)
                Status: %s
                Buy Link: %s
                """.formatted(
                listing.getProduct().getCanonicalTitle(),
                listing.getMerchantName(),
                effectivePrice,
                listing.getCurrency(),
                rule.getTargetPrice(),
                listing.getCurrency(),
                rule.getStatus(),
                listing.getProductUrl());

        if (mailSender == null) {
            log.info("[DRY-RUN EMAIL] To={} | Subject={} | Body={}", rule.getUserEmail(), subject, body);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(rule.getUserEmail());
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception ex) {
            log.warn("SMTP delivery skipped/failed for {}: {}", rule.getUserEmail(), ex.getMessage());
        }
    }
}