package com.portfolio.orderfulfillment.messaging;

import com.portfolio.orderfulfillment.messaging.event.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventLoggingListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderEventLoggingListener.class);

    @KafkaListener(topics = "${app.messaging.topics.order-events}", groupId = "order-fulfillment-audit")
    public void onOrderEvent(OrderEvent event) {
        LOGGER.info("Consumed order event type={} orderId={} status={}",
                event.type(),
                event.orderId(),
                event.status());
    }
}
