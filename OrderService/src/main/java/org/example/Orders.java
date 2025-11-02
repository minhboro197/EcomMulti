package org.example;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Orders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "grand_total")
    private BigDecimal grandTotal;

    public enum OrderStatus {
        PROCESSING,
        CONFIRMED,
        SHIPPING,
        ARRIVED
    }
    @Column(name = "order_status")
    private OrderStatus orderStatus;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "address")
    private String address;

    @Column(name = "payment_reference", nullable = true)
    private String paymentReference;

    @Column(name = "transaction_no", nullable = true)
    private String transactionNo;

    @OneToMany(mappedBy = "orders", cascade = CascadeType.ALL,orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<OrderItem> orderItems = new ArrayList<>();

}
