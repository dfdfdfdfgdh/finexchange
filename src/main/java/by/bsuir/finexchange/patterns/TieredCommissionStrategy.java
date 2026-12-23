package by.bsuir.finexchange.patterns;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TieredCommissionStrategy implements CommissionStrategy {
    private final BigDecimal baseRate;

    public TieredCommissionStrategy(BigDecimal baseRate) {
        this.baseRate = baseRate;
    }

    @Override
    public BigDecimal calculate(BigDecimal tradeValue) {
        BigDecimal effectiveRate = tradeValue.compareTo(BigDecimal.valueOf(10_000)) > 0
                ? baseRate.multiply(BigDecimal.valueOf(0.8))
                : baseRate;
        return tradeValue.multiply(effectiveRate).setScale(2, RoundingMode.HALF_UP);
    }

    /** Перегрузка метода (overloading) для явного указания множителя. */
    public BigDecimal calculate(BigDecimal tradeValue, BigDecimal multiplier) {
        return calculate(tradeValue).multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }
}
