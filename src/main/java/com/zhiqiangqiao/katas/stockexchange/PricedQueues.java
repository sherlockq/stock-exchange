package com.zhiqiangqiao.katas.stockexchange;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ConcurrentSkipListMap;

public class PricedQueues {
    private final SortedMap<Integer, Deque<Order>> queuesByPrice;

    public PricedQueues(OrderDirection orderDirection) {
        queuesByPrice = new ConcurrentSkipListMap<Integer, Deque<Order>>(
                orderDirection == OrderDirection.Buy ?
                        Comparator.reverseOrder() : Comparator.naturalOrder());
    }

    public synchronized void queue(int price, Order order) {
        Deque<Order> queue = queuesByPrice.computeIfAbsent(price, _ -> new ConcurrentLinkedDeque<>());
        queue.add(order);
    }

    public Optional<Order> topOrder() {
        Map.Entry<Integer, Deque<Order>> entry = queuesByPrice.firstEntry();
        if (entry == null) {
            return Optional.empty();
        }
        return Optional.of(entry.getValue().getFirst());
    }

    public synchronized void removeTopOrder() {
        Map.Entry<Integer, Deque<Order>> entry = queuesByPrice.firstEntry();
        if (entry == null) {
            throw new IllegalStateException();
        }
        Deque<Order> queue = entry.getValue();
        queue.remove();
        if (queue.isEmpty()) {
            queuesByPrice.remove(entry.getKey());
        }
    }

}
