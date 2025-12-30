package com.zhiqiangqiao.katas.stockexchange;


import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static com.zhiqiangqiao.katas.stockexchange.OrderDirection.Buy;
import static com.zhiqiangqiao.katas.stockexchange.OrderDirection.Sell;
import static java.util.Comparator.comparingInt;

public class Exchange {

    private final AtomicInteger lastOrderId;
    private final Map<Integer, Order> orders;

    public Exchange() {
        lastOrderId = new AtomicInteger();
        orders = new HashMap<>();
    }

    public int buy(int price, int amount) {
        return placeOrder(Buy, price, amount);
    }

    public int sell(int price, int amount) {
        return placeOrder(Sell, price, amount);
    }

    public OrderStatus state(int orderId) {
        return orders.get(orderId).toOrderStatus();
    }

    private int placeOrder(OrderDirection orderDirection, int price, int amount) {
        int orderId = newOrderId();
        orders.put(orderId, new Order(orderId, orderDirection, price, amount));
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
        Optional<Order> highestBuy = orders.values().stream()
                .filter(Order::notSettled)
                .filter(Order::isBuy)
                .max(comparingInt(Order::askOrBidPrice));
        Optional<Order> lowestSell = orders.values().stream()
                .filter(Order::notSettled)
                .filter(Order::isSell)
                .min(comparingInt(Order::askOrBidPrice));
        if (highestBuy.isEmpty() || lowestSell.isEmpty() ||
                highestBuy.get().askOrBidPrice() < lowestSell.get().askOrBidPrice()) {
            return false;
        }

        Order buy = highestBuy.get();
        Order sell = lowestSell.get();
        int tradeAmount = Math.min(buy.remaining(), sell.remaining());
        int sittingPrice = buy.orderId() < sell.orderId() ?
                buy.askOrBidPrice() : sell.askOrBidPrice();
        buy.trade(sittingPrice, tradeAmount);
        sell.trade(sittingPrice, tradeAmount);
        return true;
    }
}
