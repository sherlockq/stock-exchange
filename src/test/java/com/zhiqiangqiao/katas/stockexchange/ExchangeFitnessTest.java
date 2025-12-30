package com.zhiqiangqiao.katas.stockexchange;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ExchangeFitnessTest {

    @Test
    @Disabled
    void order_matching_performance_fitness() {
        Exchange exchange = new Exchange();
        var buyPrice = 100_00;
        for (int i = 0; i < 100000; i++) {
            exchange.buy(buyPrice, 10);
            if (i % 100 == 99) {
                buyPrice += 1;
            }
        }
        var sellId = exchange.sell(1_00, 100000);
        assertThat(exchange.state(sellId).settled()).isTrue();
    }
}
