package by.bsuir.finexchange.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Side { BUY, SELL }
    public enum Type { LIMIT, MARKET }
    public enum Status { NEW, PARTIAL, FILLED, CANCELLED, REJECTED }

    private final long orderId;
    private final long userId;
    private final long accountId;
    private final String ticker;
    private final Side side;
    private final Type type;
    private final BigDecimal price;
    private final int quantity;
    private int filledQty;
    private Status status;
    private final Instant createdAt;

    public Order(long orderId, long userId, long accountId, String ticker,
                 Side side, Type type, BigDecimal price, int quantity) {
        this.orderId = orderId;
        this.userId = userId;
        this.accountId = accountId;
        this.ticker = ticker;
        this.side = side;
        this.type = type;
        this.price = price;
        this.quantity = quantity;
        this.filledQty = 0;
        this.status = Status.NEW;
        this.createdAt = Instant.now();
    }

    public int getRemainingQty() { return quantity - filledQty; }

    public void addFill(int qty) {
        this.filledQty += qty;
        this.status = (this.filledQty >= this.quantity) ? Status.FILLED : Status.PARTIAL;
    }

    public long getOrderId() { return orderId; }
    public long getUserId() { return userId; }
    public long getAccountId() { return accountId; }
    public String getTicker() { return ticker; }
    public Side getSide() { return side; }
    public Type getType() { return type; }
    public BigDecimal getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public int getFilledQty() { return filledQty; }
    public Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
