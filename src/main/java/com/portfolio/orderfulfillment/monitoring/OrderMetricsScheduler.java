package com.portfolio.orderfulfillment.monitoring;

import com.portfolio.orderfulfillment.infrastructure.repository.OrderRepository;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class OrderMetricsScheduler {

    private final OrderMetrics orderMetrics;
    private final OrderRepository orderRepository;

    public OrderMetricsScheduler(OrderMetrics orderMetrics, OrderRepository orderRepository) {
        this.orderMetrics = orderMetrics;
        this.orderRepository = orderRepository;
    }

    @Scheduled(fixedDelayString = "${app.monitoring.overdue-orders-gauge-cache-seconds:30}000")
    public void refreshOverdueOrdersGauge() {
        orderMetrics.refreshOverdueGauge(orderRepository);
    }
}
