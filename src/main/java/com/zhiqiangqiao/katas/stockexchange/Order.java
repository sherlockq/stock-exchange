package com.zhiqiangqiao.katas.stockexchange;


import java.util.ArrayList;
import java.util.List;

public final class Order {
    private final OrderDirection orderDirection;
    private final int askOrBidPrice;
    private final int amount;
    private boolean settled;
    private List<Trade> trades;

    public Order(OrderDirection orderDirection, int askOrBidPrice, int amount) {
        this.orderDirection = orderDirection;
        this.askOrBidPrice = askOrBidPrice;
        this.amount = amount;
        settled = false;
        trades = new ArrayList<>();
    }

    public void trade(int amount) {
        trades.add(new Trade(askOrBidPrice, amount));
        if (remaining() == 0) {
            this.settled = true;
        }
    }

    public int askOrBidPrice() {
        return askOrBidPrice;
    }

    public int amount() {
        return amount;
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
}
