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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderServiceImplTest {
    @Mock
    private OrderRepository orderRepository;

    @Mock
    private TraderRepository traderRepository;

    @Mock
    private PortfolioRepository portfolioHoldingRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void shouldRejectWhenPendingOrdersExceedLimit() {

        OrderRequest request =
                OrderRequest.builder()
                        .traderId("T001")
                        .stock("AAPL")
                        .sector("TECH")
                        .quantity(10)
                        .side(OrderSide.BUY)
                        .build();

        Trader trader = Trader.builder()
                .traderId("T001")
                .build();

        when(traderRepository.findById("T001"))
                .thenReturn(Optional.of(trader));

        when(orderRepository.countByTraderIdAndStatus(
                "T001",
                OrderStatus.PENDING
        )).thenReturn(3L);

        assertThrows(
                RuntimeException.class,
                () -> orderService.placeOrder(request)
        );
    }

    @Test
    void shouldRejectSellWhenInsufficientShares() {

        OrderRequest request =
                OrderRequest.builder()
                        .traderId("T001")
                        .stock("AAPL")
                        .sector("TECH")
                        .quantity(100)
                        .side(OrderSide.SELL)
                        .build();

        Trader trader = Trader.builder()
                .traderId("T001")
                .build();

        Portfolio holding =
                Portfolio.builder()
                        .stock("AAPL")
                        .quantity(20)
                        .build();

        when(traderRepository.findById("T001"))
                .thenReturn(Optional.of(trader));

        when(orderRepository.countByTraderIdAndStatus(
                "T001",
                OrderStatus.PENDING
        )).thenReturn(0L);

        when(portfolioHoldingRepository
                .findByTraderIdAndStock(
                        "T001",
                        "AAPL"
                ))
                .thenReturn(Optional.of(holding));

        assertThrows(
                RuntimeException.class,
                () -> orderService.placeOrder(request)
        );
    }

    @Test
    void shouldFillBuyOrderSuccessfully() {

        Trader trader = Trader.builder()
                .traderId("T001")
                .build();

        Order order = Order.builder()
                .Id(1L)
                .traderId(trader.getTraderId())
                .stock("AAPL")
                .sector("TECH")
                .quantity(50)
                .side(OrderSide.BUY)
                .status(OrderStatus.PENDING)
                .build();

        Portfolio holding =
                Portfolio.builder()
                        .stock("AAPL")
                        .quantity(100)
                        .build();

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(portfolioHoldingRepository.findHoldingForUpdate(
                "T001",
                "AAPL"
        )).thenReturn(Optional.of(holding));

        when(portfolioHoldingRepository.save(any()))
                .thenReturn(holding);

        when(orderRepository.save(any()))
                .thenReturn(order);

        Order result = orderService.fillOrder(1L);

        assertEquals(OrderStatus.FILLED, result.getStatus());
        assertEquals(150, holding.getQuantity());
    }
}
