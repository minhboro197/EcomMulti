package org.example.Repository;

import org.example.FlashSale;
import org.example.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FlashSaleRepository extends JpaRepository<FlashSale, Integer> {
    Optional<FlashSale> findTopByOrderByCreatedAtDesc();
}

