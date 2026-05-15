package com.example.seveneleventest.services;

import com.example.seveneleventest.dtos.*;
import com.example.seveneleventest.entity.Order;
import com.example.seveneleventest.entity.OrderItem;
import com.example.seveneleventest.entity.Product;
import com.example.seveneleventest.entity.enums.OrderStatus;
import com.example.seveneleventest.entity.enums.ProductStatus;
import com.example.seveneleventest.repository.OrderRepository;
import com.example.seveneleventest.repository.ProductRepository;
import com.example.seveneleventest.services.IServices.OrderService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderServiceImpl(OrderRepository orderRepository,
                            ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("Order must contain at least one item");
        }

        try {
            Order order = new Order();
            order.setCustomerName(request.getCustomerName());
            order.setCustomerPhone(request.getCustomerPhone());
            order.setCustomerAddress(request.getCustomerAddress());
            order.setStatus(OrderStatus.NEW);
            order.setCreatedAt(LocalDateTime.now());
            order.setOrderCode(createOrderCode());
            order.setTotalAmount(BigDecimal.ZERO);
            BigDecimal totalAmount = BigDecimal.ZERO;

            for (OrderItemRequest itemRequest : request.getItems()) {
                Product product = productRepository.findByProductCode(itemRequest.getProductCode())
                        .orElseThrow(() -> new RuntimeException("Product not found: " + itemRequest.getProductCode()));

                if (product.getStatus() != ProductStatus.ACTIVE) {
                    throw new RuntimeException("Product is not active: " + product.getProductCode());
                }

                if (product.getStockQuantity() == null || product.getStockQuantity() <= 0) {
                    throw new RuntimeException("Product is out of stock: " + product.getProductCode());
                }

                if (itemRequest.getQuantity() == null || itemRequest.getQuantity() <= 0) {
                    throw new RuntimeException("Quantity must be greater than 0 for product: " + product.getProductCode());
                }

                if (itemRequest.getQuantity() > product.getStockQuantity()) {
                    throw new RuntimeException("Not enough stock for product: " + product.getProductCode());
                }

                BigDecimal subtotal = product.getPrice()
                        .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setProduct(product);
                orderItem.setQuantity(itemRequest.getQuantity());
                orderItem.setPriceAtPurchase(product.getPrice());
                orderItem.setSubtotal(subtotal);

                order.getItems().add(orderItem);

                totalAmount = totalAmount.add(subtotal);

                product.setStockQuantity(product.getStockQuantity() - itemRequest.getQuantity());
                product.setUpdatedAt(LocalDateTime.now());
            }

            order.setTotalAmount(totalAmount);

            Order savedOrder = orderRepository.save(order);

            return OrderResponse.builder()
                    .id(savedOrder.getId())
                    .customerName(savedOrder.getCustomerName())
                    .customerPhone(savedOrder.getCustomerPhone())
                    .customerAddress(savedOrder.getCustomerAddress())
                    .totalAmount(savedOrder.getTotalAmount())
                    .status(savedOrder.getStatus())
                    .createdAt(savedOrder.getCreatedAt())
                    .build();
        } catch (Exception ex) {
            log.error(ex.getMessage());
            throw new RuntimeException("Order was not completed", ex);
        }
    }

    @Override
    public Page<OrderSummaryResponse> findAllOrders(int page, int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

            return orderRepository.findAll(pageable)
                    .map(order -> OrderSummaryResponse.builder()
                            .OrderCode(order.getOrderCode())
                            .customerName(order.getCustomerName())
                            .customerPhone(order.getCustomerPhone())
                            .totalAmount(order.getTotalAmount())
                            .status(order.getStatus())
                            .createdAt(order.getCreatedAt())
                            .build());
        } catch ( Exception e ) {
            log.error(e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public OrderDetailResponse findOrderDetailByOrderCode(String OrderCode) {
        try {
            Order order = orderRepository.findByOrderCode(OrderCode)
                    .orElseThrow(() -> new RuntimeException("Order not found with OrderCode: " + OrderCode));
            return OrderDetailResponse.builder()
                    .id(order.getId())
                    .OrderCode(order.getOrderCode())
                    .customerName(order.getCustomerName())
                    .customerPhone(order.getCustomerPhone())
                    .customerAddress(order.getCustomerAddress())
                    .totalAmount(order.getTotalAmount())
                    .status(order.getStatus())
                    .createdAt(order.getCreatedAt())
                    .items(order.getItems().stream()
                            .map(item -> OrderItemDetailResponse.builder()
                                    .productCode(item.getProduct().getProductCode())
                                    .productName(item.getProduct().getProductName())
                                    .quantity(item.getQuantity())
                                    .priceAtPurchase(item.getPriceAtPurchase())
                                    .subtotal(item.getSubtotal())
                                    .build())
                            .toList())
                    .build();
        } catch (Exception ex) {
            log.error(ex.getMessage());
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Override
    public void updateStatus(String orderCode, UpdateOrderStatusRequest request) {
        try {
            Order order = orderRepository.findByOrderCode(orderCode)
                    .orElseThrow(() -> new RuntimeException("Order not found with order code: " + orderCode));
            if (order.getStatus().equals(OrderStatus.CONFIRMED) ||
                    order.getStatus().equals(OrderStatus.CANCELLED)) {
                throw new RuntimeException("This order can no longer be updated because it is already " + order.getStatus());
            }
            order.setStatus(request.getStatus());
            orderRepository.save(order);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            throw new RuntimeException(ex.getMessage());
        }
    }

    private String createOrderCode() {
        String prefix = "ORD-";
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder code = new StringBuilder(prefix);
        for (int i = 0; i < 8; i++) {
            int randomIndex = random.nextInt(characters.length());
            code.append(characters.charAt(randomIndex));
        }
        return code.toString();
    }
}
