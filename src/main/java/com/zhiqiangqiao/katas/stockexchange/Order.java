package com.zhiqiangqiao.katas.stockexchange;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Order {
    private final int orderId;
    private final OrderDirection orderDirection;
    private final int askOrBidPrice;
    private final int amount;
    private final List<Trade> trades;
    private int remaining;
    private boolean settled;

    public Order(int orderId, OrderDirection orderDirection, int askOrBidPrice, int amount) {
        this.orderId = orderId;
        this.orderDirection = orderDirection;
        this.askOrBidPrice = askOrBidPrice;
        this.amount = amount;
        settled = false;
        this.remaining = amount;
        trades = new ArrayList<>();
    }

    public void trade(int price, int amount) {
        trades.add(new Trade(price, amount));
        this.remaining -= amount;
        if (this.remaining == 0) {
            this.settled = true;
        }
    }

    public int askOrBidPrice() {
        return askOrBidPrice;
    }

    public boolean settled() {
        return settled;
    }

    public int remaining() {
        return remaining;
    }

    public OrderStatus toOrderStatus() {
        return new OrderStatus(settled, this.trades);
    }

    public int orderId() {
        return orderId;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return orderId == order.orderId;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(orderId);
    }
}
