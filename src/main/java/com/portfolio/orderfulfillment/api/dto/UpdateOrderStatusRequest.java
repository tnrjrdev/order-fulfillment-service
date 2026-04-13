package com.portfolio.orderfulfillment.api.dto;

import com.portfolio.orderfulfillment.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(@NotNull OrderStatus status) {
}
