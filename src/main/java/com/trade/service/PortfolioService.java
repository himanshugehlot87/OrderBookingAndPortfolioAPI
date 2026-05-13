package com.trade.service;

import com.trade.dto.AddToPortfolioRequest;
import com.trade.dto.OverlapResponse;
import com.trade.dto.PortfolioResponse;

public interface PortfolioService {
    PortfolioResponse getPortfolio(String traderId);

    void addToPortfolio(AddToPortfolioRequest request);

    OverlapResponse analyzeOverlap(String traderId);
}
