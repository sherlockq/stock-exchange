package com.zhiqiangqiao.katas.stockexchange;

import org.assertj.core.api.AbstractBooleanAssert;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ExchangeFeatureTest {

    private Exchange exchange = new Exchange();

    @Test
    void match_same_price_and_amount() {
        int buyId = exchange.buy(10_00, 50);
        assertThat(exchange.state(buyId)).isFalse();

        int sellId = exchange.sell(10_00, 50);

        assertThat(sellId).isGreaterThan(buyId);
        assertThat(exchange.state(buyId)).isTrue();
        assertThat(exchange.state(sellId)).isTrue();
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

    private void assertOrderNotSettled(int id) {
        assertThat(exchange.state(id)).isFalse();
    }

    private void assertOrderSettled(int id) {
        assertThat(exchange.state(id)).isTrue();
    }
}
