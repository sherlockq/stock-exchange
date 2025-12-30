package com.zhiqiangqiao.katas.stockexchange;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ExchangeFitnessTest {

    @Test
//    @Disabled
        // 1100ms with allOrders.values.stream
        // 612ms with buy and sell queue separately
        // 455ms if remove settled from queue
    void order_matching_performance_fitness() {
        long start = System.nanoTime();
        Exchange exchange = new Exchange();
        var buyPrice = 100_00;
        for (int i = 0; i < 50000; i++) {
            exchange.buy(buyPrice, 10);
            if (i % 100 == 99) {
                buyPrice += 1;
            }
        }
        var sellId = exchange.sell(99_00, 50000);
        assertThat(exchange.state(sellId).settled()).isTrue();
        long end = System.nanoTime();

        System.out.printf("elapsed time: %s ms%n", (end - start) / 1000_000);
    }
}
