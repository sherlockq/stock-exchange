package com.zhiqiangqiao.katas.stockexchange;


public final class Order {
    private final int orderId;
    private final OrderDirection orderDirection;
    private final int price;
    private final int amount;
    private boolean settled;

    public Order(int orderId, OrderDirection orderDirection, int price, int amount) {
        this.orderId = orderId;
        this.orderDirection = orderDirection;
        this.price = price;
        this.amount = amount;
        settled = false;
    }

    public void settle() {
        this.settled = true;
    }

    public int orderId() {
        return orderId;
    }

    public OrderDirection orderType() {
        return orderDirection;
    }

    public int price() {
        return price;
    }

    public int amount() {
        return amount;
    }

    public boolean isSettled() {
        return settled;
    }

    public boolean isBuy() {
        return this.orderDirection == OrderDirection.Buy;
    }

    public boolean isSell() {
        return this.orderDirection == OrderDirection.Sell;
    }
}
