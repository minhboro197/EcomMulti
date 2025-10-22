package org.example.Repository;

import org.example.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem,Integer> {
    //public OrderItem findByProductId(Integer productId);
}
