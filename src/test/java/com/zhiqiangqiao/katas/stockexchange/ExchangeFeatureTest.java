package com.zhiqiangqiao.katas.stockexchange;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ExchangeFeatureTest {

    private Exchange exchange = new Exchange();

    @Test
    void match_same_price_and_amount() {
        int buyId = exchange.buy(10_00, 50);
        assertOrderNotSettled(buyId);

        int sellId = exchange.sell(10_00, 50);

        assertThat(sellId).isGreaterThan(buyId);
        assertOrderSettled(buyId);
        assertOrderSettled(sellId);
    }

    @Test
    void price_and_time_priority() {
        int earliestBuy10Id = exchange.buy(10_00, 10);
        int highestBuyId = exchange.buy(20_00, 10);
        int laterBuy10Id = exchange.buy(10_00, 10);

        int firstSell10Id = exchange.sell(10_00, 10);
        assertOrderSettled(firstSell10Id);
        assertOrderSettled(highestBuyId);
        assertOrderNotSettled(earliestBuy10Id);

        int secondSell10Id = exchange.sell(10_00, 10);
        assertOrderSettled(earliestBuy10Id);
        assertOrderSettled(secondSell10Id);
        assertOrderNotSettled(laterBuy10Id);

        int thirdSell10Id = exchange.sell(10_00, 10);
        assertOrderSettled(thirdSell10Id);
        assertOrderSettled(laterBuy10Id);
    }

    @Test
    void order_could_partially_settle_with_sitting_price() {
        int sittingSellId = exchange.sell(9_30, 1);
        int bigBuyId = exchange.buy(10_00, 10);
        assertTrades(sittingSellId, true, 9_30, 1);
        assertTrades(bigBuyId, false, 9_30, 1);

        exchange.sell(10_00, 5);
        assertTrades(bigBuyId, false, 9_30, 1,
                10_00, 5);

        exchange.sell(9_30, 5);
        assertTrades(bigBuyId, true, 9_30, 1,
                10_00, 5,
                10_00, 4); // buy is earlier than the new sell, so sitting price 10 is used
    }

    @Test
    void order_is_matched_continuously() {
        for (int i = 0; i < 1000; i++) {
            exchange.buy(1_00, 1);
        }
        var sellId = exchange.sell(1_00, 1000);
        assertOrderSettled(sellId);
    }

    private void assertOrderNotSettled(int id) {
        assertThat(exchange.state(id).settled()).isFalse();
    }

    private void assertOrderSettled(int id) {
        assertThat(exchange.state(id).settled()).isTrue();
    }

    private void assertTrades(int buyId, boolean settled, int... priceAmountPairs) {
        Trade[] trades = new Trade[priceAmountPairs.length / 2];
        for (int i = 0; i < priceAmountPairs.length; i += 2) {
            trades[i / 2] = new Trade(priceAmountPairs[i], priceAmountPairs[i + 1]);
        }
        assertThat(exchange.state(buyId)).isEqualTo(new OrderStatus(settled, List.of(trades)));
    }
}
