package com.trade.entity;

import com.trade.entity.enums.OrderSide;
import com.trade.entity.enums.OrderStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    private String traderId;

    private String stock;
    private String sector;
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    private OrderSide side;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private LocalDate createOn;

    public Order(Trader trader, @NotBlank(message = "Stock is required") String stock, @NotBlank(message = "Sector is required") String sector, @NotNull(message = "Quantity is required") @Positive(message = "Quantity must be greater than 0") Integer quantity, @NotNull(message = "Side is required") OrderSide side, OrderStatus orderStatus) {
    }

}
