package com.trade.repository;

import com.trade.entity.Portfolio;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PortfolioRepository extends JpaRepository<Portfolio,Long> {
    Optional<Portfolio> findByTraderIdAndStock(String traderId, String stock);
    List<Portfolio> findByTraderId(String traderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""

            SELECT p
            FROM Portfolio p
            WHERE p.traderId = :traderId
            AND p.stock = :stock
       """)
    Optional<Portfolio> findHoldingForUpdate(
            @Param("traderId") String traderId,
            @Param("stock") String stock
    );
}
