package com.example.seveneleventest.dtos;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class OrderCreateWebRequest {
    @NotBlank(message = "Customer name cannot be empty")
    private String customerName;

    @NotBlank(message = "Customer phone cannot be empty")
    private String customerPhone;

    @NotBlank(message = "Customer address cannot be empty")
    private String customerAddress;

    private String itemsJson;
}
