package by.bsuir.finexchange.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

public record Trade(
        long tradeId,
        long buyOrderId,
        long sellOrderId,
        String ticker,
        BigDecimal price,
        int quantity,
        BigDecimal commission,
        Instant executedAt
) implements Serializable {}
