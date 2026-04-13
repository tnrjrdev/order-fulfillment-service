package com.portfolio.orderfulfillment.messaging;

import com.portfolio.orderfulfillment.domain.Order;
import com.portfolio.orderfulfillment.messaging.event.OrderEventType;

public interface OrderEventPublisher {

    void publish(Order order, OrderEventType eventType);
}
