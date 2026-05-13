package com.trade.controller;

import com.trade.dto.OrderRequest;
import com.trade.entity.Order;
import com.trade.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order placeOrder(@Valid @RequestBody OrderRequest request) {
        return orderService.placeOrder(request);
    }

    @PutMapping("/{orderId}/fill")
    public Order fillOrder(@PathVariable Long orderId) {
        return orderService.fillOrder(orderId);
    }
}
