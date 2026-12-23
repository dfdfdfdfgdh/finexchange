package by.bsuir.finexchange.model;

import java.math.BigDecimal;

public class Bond extends Security {
    private static final long serialVersionUID = 1L;
    private final BigDecimal couponRate;

    public Bond(long securityId, String ticker, String name, BigDecimal lastPrice, BigDecimal couponRate) {
        super(securityId, ticker, name, lastPrice);
        this.couponRate = couponRate;
    }

    public BigDecimal getCouponRate() { return couponRate; }

    @Override
    public String getAssetType() { return "BOND"; }
}
