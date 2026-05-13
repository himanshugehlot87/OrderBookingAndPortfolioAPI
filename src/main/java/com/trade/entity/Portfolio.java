package com.trade.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Portfolio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

   private String traderId;

    private String stock;
    private String sector;
    private Integer quantity;

    @Version
    private Long version;

    public Portfolio(Trader trader, String stock, String sector, int i) {
    }

    public Portfolio(@NotBlank(message = "Trader ID is required") String traderId, @NotBlank(message = "Stock is required") String stock, @NotBlank(message = "Sector is required") String sector, int i) {
    }
}
