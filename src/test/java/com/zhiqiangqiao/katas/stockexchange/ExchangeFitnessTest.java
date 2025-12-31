package com.zhiqiangqiao.katas.stockexchange;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Fitness tests are disabled by default and should only be considered
 * after the features are complete.
 *
 * Start with ORDER_COUNT 10000 and gradually optimise to handle 1,000,000
 * within 1s.
 **/
public class ExchangeFitnessTest {

    public static final int ORDER_COUNT = 1000000;

    @Test
//    @Disabled
    void order_matching_performance_fitness() {
        long start = System.nanoTime();
        Exchange exchange = new Exchange();
        var buyPrice = 100_00;
        for (int i = 0; i < ORDER_COUNT; i++) {
            exchange.buy(buyPrice, 10);
            if (i % 100 == 99) {
                buyPrice += 1;
            }
        }
        var sellId = exchange.sell(99_00, ORDER_COUNT);
        assertThat(exchange.state(sellId).settled()).isTrue();
        long end = System.nanoTime();

        System.out.printf("elapsed time: %s ms%n", (end - start) / ORDER_COUNT);
    }

    @Test
//    @Disabled
    void more_sparse_orders() {
        long start = System.nanoTime();
        Exchange exchange = new Exchange();
        var buyPrice = 100_00;
        for (int i = 0; i < ORDER_COUNT; i++) {
            exchange.buy(buyPrice, 10);
            if (i % 100 == 99) {
                buyPrice += 1;
            }
        }

        for (int i = 0; i < ORDER_COUNT; i++) {
            var sellId = exchange.sell(99_00, 10);
            assertThat(exchange.state(sellId).settled()).isTrue();
        }

        long end = System.nanoTime();

        System.out.printf("elapsed time: %s ms%n", (end - start) / ORDER_COUNT);
    }
}
