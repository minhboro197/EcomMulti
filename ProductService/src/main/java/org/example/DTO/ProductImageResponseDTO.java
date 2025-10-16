package org.example.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductImageResponseDTO {
    @NotNull
    private Integer id;

    @NotNull(message = "Is primary or not")
    private Boolean isPrimary;

    @NotBlank(message = "Image URL is required")
    private String imageUrl;
}
