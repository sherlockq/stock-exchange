package com.zhiqiangqiao.katas.stockexchange;


import java.util.List;

public final class Order {
    private final OrderDirection orderDirection;
    private final int price;
    private final int amount;
    private boolean settled;

    public Order(OrderDirection orderDirection, int price, int amount) {
        this.orderDirection = orderDirection;
        this.price = price;
        this.amount = amount;
        settled = false;
    }

    public void settle() {
        this.settled = true;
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

    public OrderStatus toOrderStatus() {
        return new OrderStatus(
                settled,
                settled ? List.of(new Trade(price, amount)) : List.of()
        );
    }
}
