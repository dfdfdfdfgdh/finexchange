package by.bsuir.finexchange.patterns;

import java.math.BigDecimal;

/** Паттерн Strategy: расчёт биржевой и банковской комиссии. */
public interface CommissionStrategy {
    BigDecimal calculate(BigDecimal tradeValue);
}
