package com.zhiqiangqiao.katas.stockexchange;

import org.assertj.core.api.AbstractBooleanAssert;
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
    void order_could_partially_settle() {
        int bigBuyId = exchange.buy(10_00, 10);

        exchange.sell(10_00, 5);
        assertThat(exchange.state(bigBuyId)).isEqualTo(new OrderStatus(false,
                List.of(new Trade(10_00, 5))));

        exchange.sell(10_00, 5);
        assertThat(exchange.state(bigBuyId)).isEqualTo(new OrderStatus(true,
                List.of(new Trade(10_00, 5),
                        new Trade(10_00, 5))));

    }

    private void assertOrderNotSettled(int id) {
        assertThat(exchange.state(id).settled()).isFalse();
    }

    private void assertOrderSettled(int id) {
        assertThat(exchange.state(id).settled()).isTrue();
    }
}
