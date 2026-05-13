package com.trade.service;

import com.trade.dto.*;
import com.trade.entity.Portfolio;
import com.trade.repository.PortfolioRepository;
import com.trade.util.BenchmarkBaskets;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class PortfolioServiceImpl implements PortfolioService{

    private final PortfolioRepository portfolioRepository;

    public PortfolioServiceImpl(PortfolioRepository portfolioRepository) {
        this.portfolioRepository = portfolioRepository;
    }

    @Override
    public PortfolioResponse getPortfolio(String traderId) {

        List<Portfolio> portfolio = portfolioRepository.findByTraderId(traderId);

        Map<String, Integer> positions = portfolio.stream().collect(Collectors.toMap(Portfolio::getStock, Portfolio::getQuantity));

        Map<String, Integer> sectorBreakdown =
                portfolio.stream()
                        .collect(Collectors.groupingBy(
                                Portfolio::getSector,
                                Collectors.summingInt(
                                        Portfolio::getQuantity
                                )
                        ));

        return PortfolioResponse.builder()
                .traderId(traderId)
                .positions(positions)
                .sectorBreakdown(sectorBreakdown)
                .build();
    }

    @Override
    @Transactional
    public void addToPortfolio(AddToPortfolioRequest request) {

        Portfolio portfolio = portfolioRepository.findHoldingForUpdate(request.getTraderId(), request.getStock())
                .orElseGet(() -> {

                    Portfolio newPortfolio = new Portfolio();

                    newPortfolio.setTraderId(request.getTraderId());
                    newPortfolio.setStock(request.getStock());
                    newPortfolio.setSector(request.getSector());
                    newPortfolio.setQuantity(0);

                    return newPortfolio;
                });

        portfolio.setQuantity(portfolio.getQuantity() + request.getQuantity());
        portfolioRepository.save(portfolio);
    }

    @Override
    public OverlapResponse analyzeOverlap(String traderId) {

        List<Portfolio> portfolios = portfolioRepository.findByTraderId(traderId);

        Set<String> portfolioStocks =
                portfolios.stream()
                        .map(Portfolio::getStock)
                        .collect(Collectors.toSet());

        List<BasketOverlap> overlaps = new ArrayList<>();

        double maxOverlap = 0;
        String dominantBasket = null;

        for (Map.Entry<String, Set<String>> entry : BenchmarkBaskets.BASKETS.entrySet()) {

            String basketName = entry.getKey();

            Set<String> basketStocks = entry.getValue();

            Set<String> commonStocks = new HashSet<>(portfolioStocks);

            commonStocks.retainAll(basketStocks);

            double overlap = ((2.0 * commonStocks.size()) / (portfolioStocks.size() + basketStocks.size())) * 100;

            if (overlap > maxOverlap) {
                maxOverlap = overlap;
                dominantBasket = basketName;
            }

            overlaps.add(
                    BasketOverlap.builder()
                            .basket(basketName)
                            .overlap(String.format("%.2f%%", overlap))
                            .build()
            );
        }

        String riskFlag;

        if (maxOverlap >= 60) {
            riskFlag = "HIGH";
        } else if (maxOverlap >= 40) {
            riskFlag = "MEDIUM";
        } else {
            riskFlag = "LOW";
        }

        return new OverlapResponse(
                overlaps,
                dominantBasket,
                riskFlag
                );
    }
}
