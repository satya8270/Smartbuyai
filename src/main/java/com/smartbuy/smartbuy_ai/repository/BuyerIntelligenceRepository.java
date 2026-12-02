package com.smartbuy.smartbuy_ai.repository;

import com.smartbuy.smartbuy_ai.model.BuyerIntelligenceReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BuyerIntelligenceRepository extends JpaRepository<BuyerIntelligenceReport, String> {
}