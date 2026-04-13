package com.portfolio.orderfulfillment.application.service;

import com.portfolio.orderfulfillment.api.dto.CreateOrderRequest;
import com.portfolio.orderfulfillment.api.dto.OrderResponse;
import com.portfolio.orderfulfillment.api.dto.UpdateOrderStatusRequest;
import com.portfolio.orderfulfillment.application.exception.OrderNotFoundException;
import com.portfolio.orderfulfillment.domain.Order;
import com.portfolio.orderfulfillment.domain.OrderStatus;
import com.portfolio.orderfulfillment.infrastructure.repository.OrderRepository;
import com.portfolio.orderfulfillment.messaging.OrderEventPublisher;
import com.portfolio.orderfulfillment.messaging.event.OrderEventType;
import com.portfolio.orderfulfillment.monitoring.OrderMetrics;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMetrics orderMetrics;
    private final OrderEventPublisher orderEventPublisher;

    public OrderService(OrderRepository orderRepository,
                        OrderMetrics orderMetrics,
                        OrderEventPublisher orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.orderMetrics = orderMetrics;
        this.orderEventPublisher = orderEventPublisher;
    }

    @Transactional
    @Observed(name = "orders.create", contextualName = "create-order")
    public OrderResponse create(CreateOrderRequest request) {
        Order order = new Order(
                request.customerId(),
                request.destinationZipCode(),
                request.totalAmount(),
                request.slaDeadline()
        );

        Order saved = orderRepository.save(order);
        orderMetrics.incrementCreatedOrders();
        orderMetrics.refreshOverdueGauge(orderRepository);
        orderEventPublisher.publish(saved, OrderEventType.ORDER_CREATED);
        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(UUID id) {
        return OrderResponse.from(getOrder(id));
    }

    @Transactional
    public OrderResponse updateStatus(UUID id, UpdateOrderStatusRequest request) {
        Order order = getOrder(id);
        order.advanceTo(request.status());
        Order saved = orderRepository.save(order);
        orderMetrics.refreshOverdueGauge(orderRepository);
        orderEventPublisher.publish(saved, OrderEventType.ORDER_STATUS_UPDATED);
        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listAll() {
        return orderRepository.findAll()
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    @Observed(name = "orders.overdue.search", contextualName = "find-overdue-orders")
    public List<OrderResponse> listOverdueOrders() {
        return orderRepository
                .findByStatusNotInAndSlaDeadlineBefore(
                        List.of(OrderStatus.DELIVERED, OrderStatus.CANCELLED),
                        LocalDateTime.now()
                )
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    private Order getOrder(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }
}
