package com.trade.controller;

import com.trade.dto.AddToPortfolioRequest;
import com.trade.dto.OverlapResponse;
import com.trade.dto.PortfolioResponse;
import com.trade.service.PortfolioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/portfolio")
public class PortfolioController {
    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping("/{traderId}")
    public PortfolioResponse getPortfolio(@PathVariable String traderId) {
        return portfolioService.getPortfolio(traderId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void addToPortfolio(@Valid @RequestBody AddToPortfolioRequest request) {
        portfolioService.addToPortfolio(request);
    }

    @GetMapping("/{traderId}/overlap")
    public OverlapResponse analyzeOverlap(@PathVariable String traderId) {
        return portfolioService.analyzeOverlap(traderId);
    }
}
