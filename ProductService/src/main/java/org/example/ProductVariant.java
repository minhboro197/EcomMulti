package org.example;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "product_variant")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductVariant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "price", nullable = false, precision = 10,scale = 2)
    private BigDecimal price;

    @Column(name = "stock_quantity")
    private Integer stockQuantity;

    @Column(name = "reserved_stock", nullable = false)
    private Integer reservedStock = 0;

    @Version
    private Integer version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "products_id", nullable = false)
    @JsonBackReference // Add this
    private Products product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name= "flash_sale_id")
    @JsonBackReference
    private FlashSale flashSale;

    @OneToMany(mappedBy = "productVariant", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JsonManagedReference // Add this
    private List<ProductImage> productImageList = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "create_at",nullable = true,updatable = false)
    private LocalDateTime createAt;

    @UpdateTimestamp
    @Column(name = "updated_at,")
    private LocalDateTime updatedAt;

    @Column(name = "flash_sale_active", nullable = false)
    private Boolean flashSaleActive = false;

    @Column(name = "flash_price",nullable = false, precision = 10,scale = 2)
    private BigDecimal flashPrice = BigDecimal.valueOf(0.0);

    @Column(name = "flash_sale_quantity")
    private Integer flashSaleQuantity;

    @Column(name = "sold_count", nullable = false)
    private int soldCount = 0;

    @Column(name = "start_time", nullable = true)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = true)
    private LocalDateTime endTime;

    public void addProductImage(ProductImage image) {
        // Add the child variant to this product's list
        this.productImageList.add(image);

        // Set this product as the parent on the variant
        image.setProductVariant(this);
    }
}
