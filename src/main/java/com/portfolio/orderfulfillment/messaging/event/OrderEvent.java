package com.portfolio.orderfulfillment.messaging.event;

import com.portfolio.orderfulfillment.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrderEvent(
        UUID orderId,
        String customerId,
        OrderStatus status,
        BigDecimal totalAmount,
        LocalDateTime occurredAt,
        OrderEventType type
) {
}
