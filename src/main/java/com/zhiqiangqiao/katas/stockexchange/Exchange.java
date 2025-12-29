package com.zhiqiangqiao.katas.stockexchange;


import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static com.zhiqiangqiao.katas.stockexchange.OrderDirection.Buy;
import static com.zhiqiangqiao.katas.stockexchange.OrderDirection.Sell;
import static java.util.Comparator.comparingInt;
import static java.util.function.Predicate.not;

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

    public boolean state(int orderId) {
        return orders.get(orderId).isSettled();
    }

    private int placeOrder(OrderDirection sell, int price, int amount) {
        int orderId = newOrderId();
        orders.put(orderId, new Order(orderId, sell, price, amount));
        trySettle();
        return orderId;
    }

    private int newOrderId() {
        return lastOrderId.addAndGet(1);
    }

    private void trySettle() {
        Optional<Order> highestBuy = orders.values().stream()
                .filter(not(Order::isSettled))
                .filter(Order::isBuy)
                .max(comparingInt(Order::price));
        Optional<Order> lowestSell = orders.values().stream()
                .filter(not(Order::isSettled))
                .filter(Order::isSell)
                .min(comparingInt(Order::price));
        if (highestBuy.isPresent() && lowestSell.isPresent() &&
                highestBuy.get().price() >= lowestSell.get().price()) {
            highestBuy.get().settle();
            lowestSell.get().settle();
        }
    }
}
