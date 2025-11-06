package org.example.Repository;


import jakarta.persistence.LockModeType;
import org.example.ProductVariant;
import org.example.Products;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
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
    @Query("SELECT fsp FROM ProductVariant fsp WHERE fsp.id IN :ids ORDER BY fsp.id ASC")
    List<ProductVariant> findAllByIdForUpdate(List<Integer> ids);
}
