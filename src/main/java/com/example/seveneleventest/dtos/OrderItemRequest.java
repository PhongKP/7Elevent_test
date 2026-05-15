package com.example.seveneleventest.dtos;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemRequest {

    @NotBlank(message = "Product code cannot be empty")
    private String productCode;

    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
}
