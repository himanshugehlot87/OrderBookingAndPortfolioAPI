package com.trade.service;

import com.trade.dto.OrderRequest;
import com.trade.entity.Order;

public interface OrderService {
    Order placeOrder(OrderRequest request);

    Order fillOrder(Long orderId);

    Order cancelOrder(Long orderId);
}
