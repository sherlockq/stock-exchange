package com.zhiqiangqiao.katas.stockexchange;

import java.util.List;

public record OrderStatus(boolean settled, List<Trade> trades) {
}
