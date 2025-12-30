package com.zhiqiangqiao.katas.stockexchange;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;

public class PricedQueues {
    private final OrderDirection orderDirection;
    // FIXME: not synchronised
    private final TreeMap<Integer, Deque<Order>> queuesByPrice;

    public PricedQueues(OrderDirection orderDirection) {
        this.orderDirection = orderDirection;
        queuesByPrice = new TreeMap<>();
    }

    public void queue(int price, Order order) {
        Deque<Order> queue = queuesByPrice.computeIfAbsent(price, _ -> new ConcurrentLinkedDeque<>());
        queue.add(order);
    }

    public Optional<Order> topOrder() {
        Map.Entry<Integer, Deque<Order>> entry = topPriceEntry();
        if (entry == null) {
            return Optional.empty();
        }
        return Optional.of(entry.getValue().getFirst());
    }

    public void removeTopOrder() {
        Map.Entry<Integer, Deque<Order>> entry = topPriceEntry();
        if (entry == null) {
            throw new IllegalStateException();
        }
        Deque<Order> queue = entry.getValue();
        queue.remove();
        if(queue.isEmpty()){
            queuesByPrice.remove(entry.getKey());
        }
    }

    private Map.Entry<Integer, Deque<Order>> topPriceEntry() {
        return switch (orderDirection) {
            case Buy -> queuesByPrice.lastEntry();
            case Sell -> queuesByPrice.firstEntry();
        };
    }
}
