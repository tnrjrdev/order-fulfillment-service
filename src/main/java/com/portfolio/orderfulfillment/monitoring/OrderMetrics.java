package com.portfolio.orderfulfillment.monitoring;

import com.portfolio.orderfulfillment.domain.OrderStatus;
import com.portfolio.orderfulfillment.infrastructure.repository.OrderRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class OrderMetrics {

    private final Counter createdOrdersCounter;
    private final AtomicInteger overdueOrdersGauge;

    public OrderMetrics(MeterRegistry meterRegistry, OrderRepository orderRepository) {
        this.createdOrdersCounter = Counter.builder("orders.created.total")
                .description("Quantidade total de pedidos criados")
                .register(meterRegistry);

        this.overdueOrdersGauge = new AtomicInteger();

        Gauge.builder("orders.overdue.current", overdueOrdersGauge, AtomicInteger::get)
                .description("Quantidade de pedidos com SLA vencido")
                .register(meterRegistry);

        refreshOverdueGauge(orderRepository);
    }

    public void incrementCreatedOrders() {
        createdOrdersCounter.increment();
    }

    public void refreshOverdueGauge(OrderRepository orderRepository) {
        int overdueCount = orderRepository.findByStatusNotInAndSlaDeadlineBefore(
                List.of(OrderStatus.DELIVERED, OrderStatus.CANCELLED),
                LocalDateTime.now()
        ).size();

        overdueOrdersGauge.set(overdueCount);
    }
}
