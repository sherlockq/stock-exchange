package com.zhiqiangqiao.katas.stockexchange;


import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicInteger;

import static com.zhiqiangqiao.katas.stockexchange.OrderDirection.Buy;
import static com.zhiqiangqiao.katas.stockexchange.OrderDirection.Sell;
import static java.util.Comparator.comparingInt;

public class Exchange {

    private final AtomicInteger lastOrderId;
    private final Map<Integer, Order> orders;
    private final Deque<Order> buyQueue = new ConcurrentLinkedDeque<>();
    private final Deque<Order> sellQueue = new ConcurrentLinkedDeque<>();

    public Exchange() {
        lastOrderId = new AtomicInteger();
        orders = new HashMap<>();
    }

    public int buy(int price, int amount) {
        return placeOrder(Buy, price, amount, buyQueue);
    }

    public int sell(int price, int amount) {
        return placeOrder(Sell, price, amount, sellQueue);
    }

    public OrderStatus state(int orderId) {
        return orders.get(orderId).toOrderStatus();
    }

    private synchronized int placeOrder(OrderDirection orderDirection, int price, int amount, Deque<Order> queue) {
        int orderId = newOrderId();
        Order order = new Order(orderId, orderDirection, price, amount);
        orders.put(orderId, order);
        queue.add(order);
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
        Optional<Order> highestBuy = buyQueue.stream()
                .max(comparingInt(Order::askOrBidPrice));
        Optional<Order> lowestSell = sellQueue.stream()
                .min(comparingInt(Order::askOrBidPrice));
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
            buyQueue.removeFirstOccurrence(buy);
        }
        if (sell.settled()) {
            sellQueue.removeFirstOccurrence(sell);
        }
        return true;
    }
}
