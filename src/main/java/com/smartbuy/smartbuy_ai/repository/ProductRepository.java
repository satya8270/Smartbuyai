package com.smartbuy.smartbuy_ai.repository;

import com.smartbuy.smartbuy_ai.model.Product;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {
    Optional<Product> findByGtinEan(String gtinEan);
}