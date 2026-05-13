package com.trade.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddToPortfolioRequest {

    @NotBlank(message = "Trader ID is required")
    private String traderId;

    @NotBlank(message = "Stock is required")
    private String stock;

    @NotBlank(message = "Sector is required")
    private String sector;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than 0")
    private Integer quantity;
}
