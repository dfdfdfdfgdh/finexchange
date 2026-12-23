package by.bsuir.finexchange.service;

import by.bsuir.finexchange.exceptions.ValidationException;
import by.bsuir.finexchange.model.Order;
import by.bsuir.finexchange.model.Trade;
import by.bsuir.finexchange.patterns.CommissionStrategy;
import by.bsuir.finexchange.patterns.MarketObserver;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Ядро биржевого матчинга (Price-Time Priority).
 * Потокобезопасная обработка заявок и уведомление наблюдателей (Observer).
 */
public class MatchingEngine {
    private final Map<String, PriorityQueue<Order>> buyBooks = new HashMap<>();
    private final Map<String, PriorityQueue<Order>> sellBooks = new HashMap<>();
    private final List<MarketObserver> observers = new CopyOnWriteArrayList<>();
    private final AtomicLong tradeSeq = new AtomicLong(1);
    private final CommissionStrategy commissionStrategy;

    public MatchingEngine(CommissionStrategy commissionStrategy) {
        this.commissionStrategy = commissionStrategy;
    }

    public void addObserver(MarketObserver observer) {
        observers.add(observer);
    }

    /** Статический вспомогательный метод валидации заявки. */
    public static void validate(Order order) throws ValidationException {
        if (order == null || order.getTicker() == null || order.getTicker().isBlank()) {
            throw new ValidationException("Не указан тикер ценной бумаги.");
        }
        if (order.getQuantity() <= 0) {
            throw new ValidationException("Количество лотов должно быть больше нуля.");
        }
        if (order.getType() == Order.Type.LIMIT &&
                (order.getPrice() == null || order.getPrice().compareTo(BigDecimal.ZERO) <= 0)) {
            throw new ValidationException("Лимитная заявка требует положительную цену.");
        }
    }

    public synchronized List<Trade> submitOrder(Order incoming) throws ValidationException {
        validate(incoming);
        String ticker = incoming.getTicker().toUpperCase();
        PriorityQueue<Order> buyBook = buyBooks.computeIfAbsent(ticker, k ->
                new PriorityQueue<>(Comparator.comparing(Order::getPrice).reversed()
                        .thenComparing(Order::getCreatedAt)));
        PriorityQueue<Order> sellBook = sellBooks.computeIfAbsent(ticker, k ->
                new PriorityQueue<>(Comparator.comparing(Order::getPrice)
                        .thenComparing(Order::getCreatedAt)));

        List<Trade> executed = new ArrayList<>();
        PriorityQueue<Order> opposite = (incoming.getSide() == Order.Side.BUY) ? sellBook : buyBook;

        while (incoming.getRemainingQty() > 0 && !opposite.isEmpty()) {
            Order best = opposite.peek();
            boolean priceCrossed = (incoming.getType() == Order.Type.MARKET) ||
                    (incoming.getSide() == Order.Side.BUY
                            ? incoming.getPrice().compareTo(best.getPrice()) >= 0
                            : incoming.getPrice().compareTo(best.getPrice()) <= 0);
            if (!priceCrossed) break;

            int qty = Math.min(incoming.getRemainingQty(), best.getRemainingQty());
            BigDecimal execPrice = best.getPrice();
            BigDecimal tradeVal = execPrice.multiply(BigDecimal.valueOf(qty));
            BigDecimal fee = commissionStrategy.calculate(tradeVal);

            incoming.addFill(qty);
            best.addFill(qty);
            if (best.getRemainingQty() == 0) opposite.poll();

            long buyId = (incoming.getSide() == Order.Side.BUY) ? incoming.getOrderId() : best.getOrderId();
            long sellId = (incoming.getSide() == Order.Side.SELL) ? incoming.getOrderId() : best.getOrderId();
            Trade trade = new Trade(tradeSeq.getAndIncrement(), buyId, sellId, ticker, execPrice, qty, fee, Instant.now());
            executed.add(trade);
            observers.forEach(obs -> obs.onTradeExecuted(trade));
        }

        if (incoming.getRemainingQty() > 0 && incoming.getType() == Order.Type.LIMIT) {
            (incoming.getSide() == Order.Side.BUY ? buyBook : sellBook).add(incoming);
        }
        return executed;
    }
}
