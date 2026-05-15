package com.example.seveneleventest.dtos;

import com.example.seveneleventest.entity.enums.OrderStatus;
import lombok.*;

@Data
public class UpdateOrderStatusRequest {
    private OrderStatus status;
}
