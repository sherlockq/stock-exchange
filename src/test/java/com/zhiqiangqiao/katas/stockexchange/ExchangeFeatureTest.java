package com.zhiqiangqiao.katas.stockexchange;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ExchangeFeatureTest {

    private Exchange exchange = new Exchange();

    @Test
    void match_same_price_and_amount () {
        int buyId = exchange.buy(10_00, 50);
        assertThat(exchange.state(buyId)).isFalse();

        int sellId = exchange.sell(10_00, 50);

        assertThat(sellId).isGreaterThan(buyId);
        assertThat(exchange.state(buyId)).isTrue();
        assertThat(exchange.state(sellId)).isTrue();
    }
}
