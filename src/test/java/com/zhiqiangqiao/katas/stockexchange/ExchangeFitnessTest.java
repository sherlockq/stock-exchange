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
        // 27 ms after queue by prices
        // better than liner time with 10 fold orders
    void order_matching_performance_fitness() {
        long start = System.nanoTime();
        Exchange exchange = new Exchange();
        var buyPrice = 100_00;
        for (int i = 0; i < 1000000; i++) {
            exchange.buy(buyPrice, 10);
            if (i % 100 == 99) {
                buyPrice += 1;
            }
        }
        var sellId = exchange.sell(99_00, 1000000);
        assertThat(exchange.state(sellId).settled()).isTrue();
        long end = System.nanoTime();

        System.out.printf("elapsed time: %s ms%n", (end - start) / 1000_000);
    }

    @Test
    void more_sparse_prices() {
        long start = System.nanoTime();
        Exchange exchange = new Exchange();
        var buyPrice = 100_00;
        for (int i = 0; i < 1000000; i++) {
            exchange.buy(buyPrice, 10);
            if (i % 100 == 99) {
                buyPrice += 1;
            }
        }

        for (int i = 0; i < 1000000; i++) {
            var sellId = exchange.sell(99_00, 10);
            assertThat(exchange.state(sellId).settled()).isTrue();
        }

        long end = System.nanoTime();

        System.out.printf("elapsed time: %s ms%n", (end - start) / 1000_000);
    }
}
