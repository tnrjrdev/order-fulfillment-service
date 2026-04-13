package com.portfolio.orderfulfillment.messaging;

import com.portfolio.orderfulfillment.config.MessagingProperties;
import com.portfolio.orderfulfillment.domain.Order;
import com.portfolio.orderfulfillment.messaging.event.OrderEvent;
import com.portfolio.orderfulfillment.messaging.event.OrderEventType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class KafkaOrderEventPublisher implements OrderEventPublisher {

    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaOrderEventPublisher.class);

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final MessagingProperties messagingProperties;

    public KafkaOrderEventPublisher(KafkaTemplate<String, OrderEvent> kafkaTemplate,
                                    MessagingProperties messagingProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.messagingProperties = messagingProperties;
    }

    @Override
    public void publish(Order order, OrderEventType eventType) {
        OrderEvent event = new OrderEvent(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getTotalAmount(),
                LocalDateTime.now(),
                eventType
        );

        kafkaTemplate.send(messagingProperties.getTopics().getOrderEvents(), order.getId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        LOGGER.error("Failed to publish order event for order {}", order.getId(), ex);
                        return;
                    }

                    LOGGER.info("Order event {} published for order {}", eventType, order.getId());
                });
    }
}
