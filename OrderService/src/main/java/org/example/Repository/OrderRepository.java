package org.example.Repository;

import org.example.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Orders,Integer> {
    Optional<Orders> findByPaymentReference (String paymentReference);
}
