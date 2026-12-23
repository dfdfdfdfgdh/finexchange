package by.bsuir.finexchange.patterns;

import java.math.BigDecimal;

/** Паттерн Factory Method: создание объектов стратегий комиссий по параметру конфигурации. */
public final class OperationFactory {
    private OperationFactory() {}

    public static CommissionStrategy createCommissionStrategy(String mode, BigDecimal rateOrFee) {
        return switch (mode.toUpperCase()) {
            case "FLAT" -> new FlatCommissionStrategy(rateOrFee);
            case "TIERED" -> new TieredCommissionStrategy(rateOrFee);
            default -> new TieredCommissionStrategy(BigDecimal.valueOf(0.0015));
        };
    }
}
