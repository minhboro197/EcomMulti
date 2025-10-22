package org.example.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemRequestDto {

    // Snap shot
    @NotBlank(message = "No productName in the order item")
    private String productName;

    @NotNull(message = "No price per unit in the order item")
    private BigDecimal pricePerUnit;

    @NotNull(message = "No quantity in the order item")
    private Integer quantity;

    @NotBlank(message = "No image url in order item")
    private String imageURL;

    @NotNull(message = "No product id in order item")
    private Integer productId;

    private Integer orderId;
}
