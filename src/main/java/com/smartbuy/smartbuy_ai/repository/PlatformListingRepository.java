package com.smartbuy.smartbuy_ai.repository;

import com.smartbuy.smartbuy_ai.model.PlatformListing;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlatformListingRepository extends JpaRepository<PlatformListing, Long> {
    List<PlatformListing> findByProductId(String productId);
    Optional<PlatformListing> findByProductIdAndMerchantNameAndPlatformSku(
            String productId, String merchantName, String platformSku);
}