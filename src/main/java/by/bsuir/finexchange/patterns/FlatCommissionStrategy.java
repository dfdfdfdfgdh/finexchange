package by.bsuir.finexchange.patterns;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FlatCommissionStrategy implements CommissionStrategy {
    private final BigDecimal flatFee;

    public FlatCommissionStrategy(BigDecimal flatFee) {
        this.flatFee = flatFee;
    }

    @Override
    public BigDecimal calculate(BigDecimal tradeValue) {
        return flatFee.setScale(2, RoundingMode.HALF_UP);
    }
}
