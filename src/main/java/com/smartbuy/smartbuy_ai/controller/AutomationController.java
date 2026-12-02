package com.smartbuy.smartbuy_ai.controller;

import com.smartbuy.smartbuy_ai.model.PurchasingAutomation;
import com.smartbuy.smartbuy_ai.repository.PurchasingAutomationRepository;
import com.smartbuy.smartbuy_ai.service.PurchasingAutomationService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/automations")
public class AutomationController {

    private final PurchasingAutomationService automationService;
    private final PurchasingAutomationRepository automationRepository;

    public AutomationController(
            PurchasingAutomationService automationService,
            PurchasingAutomationRepository automationRepository) {
        this.automationService = automationService;
        this.automationRepository = automationRepository;
    }

    public record CreateAutomationRequest(
            String userId,
            String userEmail,
            String productId,
            BigDecimal targetPrice,
            boolean autoBuyEnabled,
            boolean restockRadarEnabled,
            String encryptedPaymentToken) {
    }

    @PostMapping
    public ResponseEntity create(@RequestBody CreateAutomationRequest request) {
        PurchasingAutomation rule = automationService.createRule(
                request.userId(),
                request.userEmail(),
                request.productId(),
                request.targetPrice(),
                request.autoBuyEnabled(),
                request.restockRadarEnabled(),
                request.encryptedPaymentToken());

        return ResponseEntity.ok(Map.of(
                "automationId", rule.getId(),
                "productId", rule.getProduct().getId(),
                "targetPrice", rule.getTargetPrice(),
                "autoBuyEnabled", rule.getAutoBuyEnabled(),
                "status", rule.getStatus()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PurchasingAutomation>> listByUser(@PathVariable String userId) {
        return ResponseEntity.ok(automationRepository.findByUserIdOrderByCreatedAtDesc(userId));
    }
}