package com.trade.service;

import com.trade.dto.OrderRequest;
import com.trade.entity.Order;
import com.trade.entity.Portfolio;
import com.trade.entity.Trader;
import com.trade.entity.enums.OrderSide;
import com.trade.entity.enums.OrderStatus;
import com.trade.repository.OrderRepository;
import com.trade.repository.PortfolioRepository;
import com.trade.repository.TraderRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Transactional
public class OrderServiceImpl implements OrderService{

    private final OrderRepository orderRepository;
    private final TraderRepository traderRepository;
    private final PortfolioRepository portfolioRepository;

    public OrderServiceImpl(OrderRepository orderRepository, TraderRepository traderRepository, PortfolioRepository portfolioRepository) {
        this.orderRepository = orderRepository;
        this.traderRepository = traderRepository;
        this.portfolioRepository = portfolioRepository;
    }

    @Override
    public Order placeOrder(OrderRequest request) {
        Trader trader = traderRepository.findById(request.getTraderId()).orElseGet(() ->
                traderRepository.save(new Trader(request.getTraderId())));
        long pendingOrders = orderRepository.countByTraderIdAndStatus(trader.getTraderId(), OrderStatus.PENDING);
        if(pendingOrders >= 3){
            throw new RuntimeException(
                    "Trader cannot have more than 3 pending orders"
            );
        }
        if(request.getSide() == OrderSide.SELL){
            Portfolio portfolio = portfolioRepository.findByTraderIdAndStock(trader.getTraderId(),request.getStock()).orElseThrow(()->new RuntimeException("No holdings found for sell order"));
            if(portfolio.getQuantity() < request.getQuantity()){
                throw new RuntimeException("Insufficient share for sell order");
            }
        }
        Order order = Order.builder()
                .traderId(request.getTraderId())
                .stock(request.getStock())
                .sector(request.getSector())
                .quantity(request.getQuantity())
                .side(request.getSide())
                .status(OrderStatus.PENDING)
                .build();


        return orderRepository.save(order);
    }

    @Override
    public Order fillOrder(Long orderId) {

        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Only pending orders can be filled");
        }
        Optional<Portfolio> existingHolding = portfolioRepository.findHoldingForUpdate(order.getTraderId(), order.getStock());
        Portfolio holding;
        if (existingHolding.isPresent()) {
            holding = existingHolding.get();
        } else {
            holding = new Portfolio(
                    order.getTraderId(),
                    order.getStock(),
                    order.getSector(),
                    0);
        }

        if (order.getSide() == OrderSide.BUY) {
            holding.setQuantity(holding.getQuantity() + order.getQuantity());
        } else {
            if (holding.getQuantity() < order.getQuantity()) {
                throw new RuntimeException("Insufficient shares while filling sell order");
            }
            holding.setQuantity(holding.getQuantity() - order.getQuantity());
        }
        portfolioRepository.save(holding);
        order.setStatus(OrderStatus.FILLED);
        return orderRepository.save(order);
    }

    @Override
    public Order cancelOrder(Long orderId) {

        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Only pending orders can be cancelled");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }
}
