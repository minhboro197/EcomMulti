package org.example;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.ShoppingCart;

import java.math.BigDecimal;

@Entity
@Table(name = "basket_item")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BasketItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // The parent shopping cart this item belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shopping_cart_id")
    @JsonBackReference
    private ShoppingCart shoppingCart;

    // The product being added to the cart
    //@ManyToOne(fetch = FetchType.LAZY)
    //@JoinColumn(name = "product_id")
    //private Products product;
    @Column(name = "product_id",nullable = false)
    private Integer productId;

    @Column(name = "name")
    private String name;

    @Column(name = "variant_name")
    private String variantName;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private BigDecimal price;

}
