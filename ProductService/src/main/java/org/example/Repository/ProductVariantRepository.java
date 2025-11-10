package org.example.Repository;


import jakarta.persistence.LockModeType;
import org.example.ProductVariant;
import org.example.Products;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Integer> {
    List<ProductVariant> findAllByIdIn(List<Integer> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT fsp FROM ProductVariant fsp WHERE fsp.id = :id")
    Optional<ProductVariant> findByIdForUpdate(Integer id);

    // Order by to prevent deadlock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT pv FROM ProductVariant pv
    WHERE pv.id IN :ids
      AND pv.flashSaleActive = TRUE
      AND pv.startTime <= CURRENT_TIMESTAMP
      AND pv.endTime >= CURRENT_TIMESTAMP
    ORDER BY pv.id ASC
    """)
    List<ProductVariant> findAllActiveFlashSaleByIdForUpdate(List<Integer> ids);

    @Modifying
    @Query("UPDATE ProductVariant f " +
            "SET f.flashSaleActive = FALSE " +
            "WHERE f.flashSaleActive = TRUE " +
            "AND f.endTime < CURRENT_TIMESTAMP")
    int deactivateExpiredFlashSales();
}
