package com.trade.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BasketOverlap {

    private String basket;

    private String overlap;
}
