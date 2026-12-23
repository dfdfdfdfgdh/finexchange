package by.bsuir.finexchange.patterns;

import by.bsuir.finexchange.model.Trade;

/** Паттерн Observer: подписка на события исполненных сделок и котировок. */
public interface MarketObserver {
    void onTradeExecuted(Trade trade);
}
