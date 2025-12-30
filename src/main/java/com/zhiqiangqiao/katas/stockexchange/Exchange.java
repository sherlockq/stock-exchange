package com.zhiqiangqiao.katas.stockexchange;


import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static com.zhiqiangqiao.katas.stockexchange.OrderDirection.Buy;
import static com.zhiqiangqiao.katas.stockexchange.OrderDirection.Sell;

public class Exchange {

    private final AtomicInteger lastOrderId;
    private final Map<Integer, Order> orders;
    private final PricedQueues buys = new PricedQueues(Buy);
    private final PricedQueues sells = new PricedQueues(Sell);

    public Exchange() {
        lastOrderId = new AtomicInteger();
        orders = new HashMap<>();
    }

    public int buy(int price, int amount) {
        return placeOrder(Buy, price, amount, buys);
    }

    public int sell(int price, int amount) {
        return placeOrder(Sell, price, amount, sells);
    }

    public OrderStatus state(int orderId) {
        return orders.get(orderId).toOrderStatus();
    }

    private synchronized int placeOrder(OrderDirection orderDirection, int price, int amount, PricedQueues queues) {
        int orderId = newOrderId();
        Order order = new Order(orderId, orderDirection, price, amount);
        orders.put(orderId, order);
        queues.queue(price, order);
        settleAsMuchAsPossible();
        return orderId;
    }

    private int newOrderId() {
        return lastOrderId.addAndGet(1);
    }

    private void settleAsMuchAsPossible() {
        while (settleOnce()) {

        }
    }

    private boolean settleOnce() {
        Optional<Order> highestBuy = buys.topOrder();
        Optional<Order> lowestSell = sells.topOrder();
        if (highestBuy.isEmpty() || lowestSell.isEmpty() ||
                highestBuy.get().askOrBidPrice() < lowestSell.get().askOrBidPrice()) {
            return false;
        }

        Order buy = highestBuy.get();
        Order sell = lowestSell.get();
        int tradeAmount = Math.min(buy.remaining(), sell.remaining());
        int sittingPrice = buy.orderId() < sell.orderId() ? buy.askOrBidPrice() : sell.askOrBidPrice();
        buy.trade(sittingPrice, tradeAmount);
        sell.trade(sittingPrice, tradeAmount);
        if (buy.settled()) {
            buys.removeTopOrder();
        }
        if (sell.settled()) {
            sells.removeTopOrder();
        }
        return true;
    }
}
