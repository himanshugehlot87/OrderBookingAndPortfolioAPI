package com.trade.dto;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortfolioResponse {

    private String traderId;

    private Map<String, Integer> positions;

    private Map<String, Integer> sectorBreakdown;
}
