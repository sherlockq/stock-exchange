package com.zhiqiangqiao.katas.stockexchange;

import org.assertj.core.api.AbstractBooleanAssert;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExchangeTest {

    public static final int PRICE = 10_00;
    private Exchange exchange = new Exchange();

    @Test
    void only_buy_wont_match() {
        int id = exchange.buy(PRICE, 1);

        assertOrderNotSettled(id);
    }

    @Test
    void only_sell_wont_match() {
        int id = exchange.sell(PRICE, 1);

        assertOrderNotSettled(id);
    }

    @Test
    void same_price_same_amount_would_match() {
        int buyId = exchange.buy(PRICE, 1);

        int sellId = exchange.sell(PRICE, 1);

        assertOrderSettled(buyId);
        assertOrderSettled(sellId);
    }

    @Test
    void lower_buy_price_than_sell_wont_match() {
        int id = exchange.buy(PRICE, 1);

        exchange.sell(PRICE + 1, 1);

        assertOrderNotSettled(id);
    }

    @Test
    void match_order_by_price() {
        int lowBuyId = exchange.buy(PRICE, 1);
        int sellId = exchange.sell(PRICE + 1, 1);

        int buyId = exchange.buy(PRICE + 1, 1);

        assertOrderSettled(buyId);
        assertOrderSettled(sellId);
        assertOrderNotSettled(lowBuyId);
    }

    @Test
    void settled_order_wont_match_again() {
        exchange.buy(PRICE, 1);
        exchange.sell(PRICE, 1);

        int secondSellId = exchange.sell(PRICE, 1);
        assertOrderNotSettled(secondSellId);

        int secondBuyId = exchange.buy(PRICE, 1);
        assertOrderSettled(secondBuyId);
        assertOrderSettled(secondSellId);
    }

    private AbstractBooleanAssert<?> assertOrderNotSettled(int id) {
        return assertThat(exchange.state(id).settled()).isFalse();
    }

    private AbstractBooleanAssert<?> assertOrderSettled(int id) {
        return assertThat(exchange.state(id).settled()).isTrue();
    }
}