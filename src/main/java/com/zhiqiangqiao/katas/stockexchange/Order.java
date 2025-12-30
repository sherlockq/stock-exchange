package com.zhiqiangqiao.katas.stockexchange;


import java.util.ArrayList;
import java.util.List;

public final class Order {
    private final int orderId;
    private final OrderDirection orderDirection;
    private final int askOrBidPrice;
    private final int amount;
    private final List<Trade> trades;
    private boolean settled;

    public Order(int orderId, OrderDirection orderDirection, int askOrBidPrice, int amount) {
        this.orderId = orderId;
        this.orderDirection = orderDirection;
        this.askOrBidPrice = askOrBidPrice;
        this.amount = amount;
        settled = false;
        trades = new ArrayList<>();
    }

    public void trade(int price, int amount) {
        trades.add(new Trade(price, amount));
        if (remaining() == 0) {
            this.settled = true;
        }
    }

    public int askOrBidPrice() {
        return askOrBidPrice;
    }

    public boolean notSettled() {
        return !settled;
    }

    public int remaining() {
        return amount - this.trades.stream().mapToInt(Trade::amount).sum();
    }

    public boolean isBuy() {
        return this.orderDirection == OrderDirection.Buy;
    }

    public boolean isSell() {
        return this.orderDirection == OrderDirection.Sell;
    }

    public OrderStatus toOrderStatus() {
        return new OrderStatus(settled, this.trades);
    }

    public int orderId() {
        return orderId;
    }
}
