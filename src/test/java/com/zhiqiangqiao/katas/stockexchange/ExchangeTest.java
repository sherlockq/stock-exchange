package com.zhiqiangqiao.katas.stockexchange;

import org.assertj.core.api.AbstractBooleanAssert;
import org.junit.jupiter.api.Test;

import java.util.List;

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

    @Test
    void partially_match_by_order() {
        var buyId = exchange.buy(PRICE, 10);

        exchange.sell(PRICE, 1);
        exchange.sell(PRICE - 1, 2);
        exchange.sell(PRICE + 1, 2); // won't match
        var partialSellId = exchange.sell(PRICE, 10);

        assertTrades(buyId, true, PRICE, 1, PRICE, 2, PRICE, 7);
        assertTrades(partialSellId, false, PRICE, 7);
    }

    @Test
    void sitting_price_take_priority() {
        var sittingSellId = exchange.sell(PRICE - 10, 1);
        var buyId = exchange.buy(PRICE, 1);

        assertTrades(buyId, true, PRICE - 10, 1);
        assertTrades(sittingSellId, true, PRICE - 10, 1);
    }

    private void assertTrades(int buyId, boolean settled, int... priceAmountPairs) {
        Trade[] trades = new Trade[priceAmountPairs.length / 2];
        for (int i = 0; i < priceAmountPairs.length; i += 2) {
            trades[i / 2] = new Trade(priceAmountPairs[i], priceAmountPairs[i + 1]);
        }
        assertThat(exchange.state(buyId)).isEqualTo(new OrderStatus(settled, List.of(trades)));
    }

    private void assertOrderNotSettled(int id) {
        assertThat(exchange.state(id).settled()).isFalse();
    }

    private void assertOrderSettled(int id) {
        assertThat(exchange.state(id).settled()).isTrue();
    }
}