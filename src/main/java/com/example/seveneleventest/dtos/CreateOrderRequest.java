package com.example.seveneleventest.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {
    @NotBlank(message = "Customer name cannot be empty")
    private String customerName;

    @NotBlank(message = "Customer phone cannot be empty")
    private String customerPhone;

    @NotBlank(message = "Customer address cannot be empty")
    private String customerAddress;

    @Valid
    @NotEmpty(message = "Order items cannot be empty")
    private List<OrderItemRequest> items;
}
