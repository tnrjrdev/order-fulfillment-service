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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMetrics orderMetrics;

    @Mock
    private OrderEventPublisher orderEventPublisher;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, orderMetrics, orderEventPublisher);
    }

    @Test
    void shouldCreateOrderWithCreatedStatus() {
        CreateOrderRequest request = new CreateOrderRequest(
                "CUST-001",
                "04538-132",
                BigDecimal.valueOf(799.90),
                LocalDateTime.now().plusDays(2)
        );

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.create(request);

        assertEquals(OrderStatus.CREATED, response.status());
        assertEquals("CUST-001", response.customerId());
        verify(orderMetrics, times(1)).incrementCreatedOrders();
        verify(orderEventPublisher, times(1)).publish(any(Order.class), any(OrderEventType.class));
    }

    @Test
    void shouldAdvanceOrderStatus() {
        UUID id = UUID.randomUUID();
        Order order = new Order("CUST-002", "01010-000", BigDecimal.TEN, LocalDateTime.now().plusHours(4));

        when(orderRepository.findById(id)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.updateStatus(id, new UpdateOrderStatusRequest(OrderStatus.PROCESSING));

        assertEquals(OrderStatus.PROCESSING, response.status());
        verify(orderEventPublisher, times(1)).publish(any(Order.class), any(OrderEventType.class));
    }

    @Test
    void shouldThrowWhenOrderDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(orderRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.findById(id));
    }

    @Test
    void shouldListOverdueOrders() {
        Order overdueOrder = new Order("CUST-003", "22041-001", BigDecimal.valueOf(55.50), LocalDateTime.now().minusHours(1));

        when(orderRepository.findByStatusNotInAndSlaDeadlineBefore(any(), any()))
                .thenReturn(List.of(overdueOrder));

        List<OrderResponse> responses = orderService.listOverdueOrders();

        assertEquals(1, responses.size());
        assertEquals(true, responses.get(0).overdue());
    }
}
