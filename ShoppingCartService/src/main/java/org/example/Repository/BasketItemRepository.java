package org.example.Repository;


import org.example.BasketItem;
import org.example.ShoppingCart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface BasketItemRepository extends JpaRepository<BasketItem,Integer> {
    Optional<BasketItem> findByProductId(Integer productId);
    Optional<BasketItem> findByShoppingCartIdAndProductId(Integer shoppingCartId, Integer productId);
    List<BasketItem> findAllByShoppingCartIdAndProductIdIn(Integer shoppingCartId,List<Integer> productIds);
    void deleteAllByShoppingCartIdAndProductIdIn(Integer shoppingCartId, List<Integer> productIds);
}
