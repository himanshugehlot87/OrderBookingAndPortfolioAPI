package com.trade.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OverlapResponse {

    private List<BasketOverlap> overlaps;

    private String dominantBasket;

    private String riskFlag;
}
