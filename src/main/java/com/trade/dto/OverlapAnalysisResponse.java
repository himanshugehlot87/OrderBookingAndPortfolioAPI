package com.trade.dto;


import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OverlapAnalysisResponse {

    private List<BasketOverlap> overlaps;

    private String dominantBasket;

    private String riskFlag;
}
