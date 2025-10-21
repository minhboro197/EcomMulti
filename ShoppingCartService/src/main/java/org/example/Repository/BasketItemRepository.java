package org.example.Repository;


import org.example.BasketItem;
import org.example.ShoppingCart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BasketItemRepository extends JpaRepository<BasketItem,Integer> {
    Optional<BasketItem> findByProductId(Integer productId);
}
