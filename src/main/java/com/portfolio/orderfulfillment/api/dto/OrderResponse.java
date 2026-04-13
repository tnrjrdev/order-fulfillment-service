package com.portfolio.orderfulfillment.api.dto;

import com.portfolio.orderfulfillment.domain.Order;
import com.portfolio.orderfulfillment.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String customerId,
        String destinationZipCode,
        BigDecimal totalAmount,
        OrderStatus status,
        LocalDateTime slaDeadline,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        boolean overdue
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getDestinationZipCode(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getSlaDeadline(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.isOverdue()
        );
    }
}
