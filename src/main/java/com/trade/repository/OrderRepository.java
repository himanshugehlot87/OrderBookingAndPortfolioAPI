package com.trade.repository;

import com.trade.entity.Order;
import com.trade.entity.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order,Long> {
    long countByTraderIdAndStatus(String traderId,OrderStatus orderStatus);
}
