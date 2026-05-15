package com.example.seveneleventest.controller;

import com.example.seveneleventest.dtos.*;
import com.example.seveneleventest.entity.enums.OrderStatus;
import com.example.seveneleventest.services.IServices.OrderService;
import com.example.seveneleventest.services.IServices.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Controller
@RequestMapping("/admin/orders")
public class OrderController {
    private final ProductService productService;
    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    public OrderController(ProductService productService, ObjectMapper objectMapper,
                           OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/create")
    public String showCreateOrderPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            Model model
    ) {
        Page<ProductResponse> productPage = productService.findAll(page, size);

        if (!model.containsAttribute("orderForm")) {
            model.addAttribute("orderForm", new OrderCreateWebRequest());
        }

        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("size", size);

        return "admin/orders/order-create";
    }

    @PostMapping
    public String createOrder(
            @Valid @ModelAttribute("orderForm") OrderCreateWebRequest form,
            BindingResult bindingResult,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            Model model
    ) {
        Page<ProductResponse> productPage = productService.findAll(page, size);
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("size", size);

        if (bindingResult.hasErrors()) {
            return "admin/orders/order-create";
        }

        try {
            List<OrderItemRequest> items = objectMapper.readValue(
                    form.getItemsJson(),
                    new TypeReference<List<OrderItemRequest>>() {}
            );

            if (items == null || items.isEmpty()) {
                model.addAttribute("errorMessage", "Please select at least one product.");
                return "admin/orders/order-create";
            }

            CreateOrderRequest request = CreateOrderRequest.builder()
                    .customerName(form.getCustomerName())
                    .customerPhone(form.getCustomerPhone())
                    .customerAddress(form.getCustomerAddress())
                    .items(items)
                    .build();

            OrderResponse orderResponse = orderService.createOrder(request);
            model.addAttribute("order", orderResponse);

            return "admin/orders/order-success";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Invalid order data.");
            return "admin/orders/order-create";
        }
    }

    @GetMapping
    public String listOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model
    ) {
        Page<OrderSummaryResponse> orderPage = orderService.findAllOrders(page, size);

        model.addAttribute("orders", orderPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", orderPage.getTotalPages());
        model.addAttribute("size", size);

        return "admin/orders/order-list";
    }

    @GetMapping("/{orderCode}")
    public String viewOrderDetail(@PathVariable String orderCode, Model model) {
        OrderDetailResponse order = orderService.findOrderDetailByOrderCode(orderCode);
        UpdateOrderStatusRequest statusForm = new UpdateOrderStatusRequest();
        statusForm.setStatus(order.getStatus());
        model.addAttribute("order", order);
        model.addAttribute("statusForm", statusForm);
        model.addAttribute("allStatuses", OrderStatus.values());
        return "admin/orders/order-detail";
    }

    @PostMapping("/{orderCode}/status")
    public String updateOrderStatus(@PathVariable String orderCode,
                                    @ModelAttribute("statusForm") UpdateOrderStatusRequest request,
                                    Model model)
    {
        try {
            orderService.updateStatus(orderCode, request);
            return "redirect:/admin/orders/" + orderCode;
        } catch (RuntimeException ex) {
            OrderDetailResponse order = orderService.findOrderDetailByOrderCode(orderCode);
            model.addAttribute("order", order);
            model.addAttribute("statusForm", request);
            model.addAttribute("allStatuses", OrderStatus.values());
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/orders/order-detail";
        }
    }
}
