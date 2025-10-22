package org.example.Dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequestDto {
    private BigDecimal grandTotal;

    private String orderStatus; // Using String for flexibility

    @NotNull(message = "No user in order")
    private int userId; // Nested DTO for customer info

    @NotNull(message = "No address in order")
    private String address; // Nested DTO for the address

    @NotNull(message = "No Items in order")
    @Singular
    private List<OrderItemRequestDto> items = new ArrayList<>(); // A list of item DTOs
}
