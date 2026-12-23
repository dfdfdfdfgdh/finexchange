package by.bsuir.finexchange;

import by.bsuir.finexchange.exceptions.ValidationException;
import by.bsuir.finexchange.model.Order;
import by.bsuir.finexchange.model.Trade;
import by.bsuir.finexchange.patterns.TieredCommissionStrategy;
import by.bsuir.finexchange.service.MatchingEngine;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MatchingEngineTest {
    @Test
    void matchesCrossingLimitOrders() throws ValidationException {
        MatchingEngine engine = new MatchingEngine(new TieredCommissionStrategy(BigDecimal.valueOf(0.0015)));
        Order sell = new Order(1L, 4L, 3L, "AAPL", Order.Side.SELL, Order.Type.LIMIT, BigDecimal.valueOf(198.50), 10);
        Order buy  = new Order(2L, 3L, 1L, "AAPL", Order.Side.BUY,  Order.Type.LIMIT, BigDecimal.valueOf(199.00), 6);

        assertTrue(engine.submitOrder(sell).isEmpty());
        List<Trade> trades = engine.submitOrder(buy);
        assertEquals(1, trades.size());
        assertEquals(6, trades.get(0).quantity());
        assertEquals(0, trades.get(0).price().compareTo(BigDecimal.valueOf(198.50)));
        assertEquals(Order.Status.FILLED, buy.getStatus());
        assertEquals(Order.Status.PARTIAL, sell.getStatus());
    }
}
