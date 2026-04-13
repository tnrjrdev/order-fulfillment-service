package com.portfolio.orderfulfillment.infrastructure.repository;

import com.portfolio.orderfulfillment.domain.Order;
import com.portfolio.orderfulfillment.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findByStatus(OrderStatus status);

    List<Order> findByStatusNotInAndSlaDeadlineBefore(List<OrderStatus> statuses, LocalDateTime deadline);
}
