package by.bsuir.finexchange.model;

import java.math.BigDecimal;

public class Stock extends Security {
    private static final long serialVersionUID = 1L;
    private final BigDecimal dividendYield;

    public Stock(long securityId, String ticker, String name, BigDecimal lastPrice, BigDecimal dividendYield) {
        super(securityId, ticker, name, lastPrice);
        this.dividendYield = dividendYield;
    }

    public BigDecimal getDividendYield() { return dividendYield; }

    @Override
    public String getAssetType() { return "STOCK"; }
}
