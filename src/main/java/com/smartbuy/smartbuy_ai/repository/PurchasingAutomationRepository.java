package com.smartbuy.smartbuy_ai.repository;

import com.smartbuy.smartbuy_ai.model.PurchasingAutomation;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchasingAutomationRepository extends JpaRepository<PurchasingAutomation, Long> {

    List<PurchasingAutomation> findByProductIdAndStatusAndTargetPriceGreaterThanEqual(
            String productId, String status, BigDecimal currentPrice);

    List<PurchasingAutomation> findByUserIdOrderByCreatedAtDesc(String userId);
}