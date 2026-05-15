package com.example.seveneleventest.services.IServices;

import com.example.seveneleventest.dtos.*;
import org.springframework.data.domain.Page;

public interface OrderService {
    OrderResponse createOrder (CreateOrderRequest request);
    Page<OrderSummaryResponse> findAllOrders(int page, int size);
    OrderDetailResponse findOrderDetailByOrderCode(String OrderCode);
    void updateStatus(String orderCode, UpdateOrderStatusRequest request);
}
