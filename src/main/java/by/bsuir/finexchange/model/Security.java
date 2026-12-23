package by.bsuir.finexchange.model;

import java.io.Serializable;
import java.math.BigDecimal;

public abstract class Security implements Serializable {
    private static final long serialVersionUID = 1L;
    protected final long securityId;
    protected final String ticker;
    protected final String name;
    protected BigDecimal lastPrice;

    protected Security(long securityId, String ticker, String name, BigDecimal lastPrice) {
        this.securityId = securityId;
        this.ticker = ticker;
        this.name = name;
        this.lastPrice = lastPrice;
    }

    public abstract String getAssetType();

    public long getSecurityId() { return securityId; }
    public String getTicker() { return ticker; }
    public String getName() { return name; }
    public BigDecimal getLastPrice() { return lastPrice; }
    public void setLastPrice(BigDecimal lastPrice) { this.lastPrice = lastPrice; }
}
