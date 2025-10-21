package org.example.DTO;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.ShoppingCart;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BasketItemResponseDto {
    private Integer id;

    private Integer productId;

    private String name;

    private String variantName;

    private String imageUrl;

    private int quantity;

    private BigDecimal price;
}
