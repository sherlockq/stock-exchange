package com.zhiqiangqiao.katas.stockexchange;

import org.junit.jupiter.api.Test;

import static com.zhiqiangqiao.katas.stockexchange.OrderDirection.Buy;
import static com.zhiqiangqiao.katas.stockexchange.OrderDirection.Sell;
import static org.assertj.core.api.Assertions.assertThat;

class PricedQueuesTest {

    public static final int LOW_PRICE = 100_00;
    public static final int HIGH_PRICE = 110_00;
    private PricedQueues buyQueues = new PricedQueues(Buy);
    private PricedQueues sellQueues = new PricedQueues(Sell);

    @Test
    void queue_and_get_the_highest_for_buy() {
        buyQueues.queue(LOW_PRICE, orderOfId(1));
        buyQueues.queue(HIGH_PRICE, orderOfId(2));
        buyQueues.queue(HIGH_PRICE, orderOfId(3));
        assertThat(buyQueues.topOrder()).contains(orderOfId(2));
        assertThat(buyQueues.topOrder()).contains(orderOfId(2));
    }

    @Test
    void queue_and_get_the_lowest_for_sell() {
        sellQueues.queue(LOW_PRICE, orderOfId(1));
        sellQueues.queue(LOW_PRICE, orderOfId(3));
        sellQueues.queue(HIGH_PRICE, orderOfId(2));
        assertThat(sellQueues.topOrder()).contains(orderOfId(1));
    }

    @Test
    void remove_top_and_return_next_top_correctly_for_buy() {
        buyQueues.queue(LOW_PRICE, orderOfId(1));
        buyQueues.queue(HIGH_PRICE, orderOfId(2));
        buyQueues.queue(HIGH_PRICE, orderOfId(3));

        buyQueues.removeTopOrder();
        assertThat(buyQueues.topOrder()).contains(orderOfId(3));

        buyQueues.removeTopOrder();
        assertThat(buyQueues.topOrder()).contains(orderOfId(1));
    }

    @Test
    void remove_top_and_return_next_top_correctly_for_sell() {
        sellQueues.queue(LOW_PRICE, orderOfId(1));
        sellQueues.queue(LOW_PRICE, orderOfId(3));
        sellQueues.queue(HIGH_PRICE, orderOfId(2));

        sellQueues.removeTopOrder();
        assertThat(sellQueues.topOrder()).contains(orderOfId(3));

        sellQueues.removeTopOrder();
        assertThat(sellQueues.topOrder()).contains(orderOfId(2));
    }

    private static Order orderOfId(int id) {
        return new Order(id, Buy, 0, 0);
    }
}