package com.example.seveneleventest.dtos;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductUpdate {
    @NotBlank(message = "Name cannot be empty")
    private String name;

    private String description;

    @NotNull(message = "Price cannot be null")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    @NotNull(message = "Stock Quantity cannot be null")
    @Min(value = 0, message = "Stock Quantity cannot be less than 0")
    private Integer stockQuantity;

    private String status;

    private String imageUrl;
}
