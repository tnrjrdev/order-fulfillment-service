package com.portfolio.orderfulfillment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 50)
    private String customerId;

    @Column(nullable = false, length = 9)
    private String destinationZipCode;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    @Column(nullable = false)
    private LocalDateTime slaDeadline;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Order() {
    }

    public Order(String customerId, String destinationZipCode, BigDecimal totalAmount, LocalDateTime slaDeadline) {
        this.customerId = customerId;
        this.destinationZipCode = destinationZipCode;
        this.totalAmount = totalAmount;
        this.slaDeadline = slaDeadline;
        this.status = OrderStatus.CREATED;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public void advanceTo(OrderStatus newStatus) {
        validateTransition(newStatus);
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isOverdue() {
        return status != OrderStatus.DELIVERED
                && status != OrderStatus.CANCELLED
                && slaDeadline.isBefore(LocalDateTime.now());
    }

    private void validateTransition(OrderStatus newStatus) {
        if (this.status == OrderStatus.CANCELLED || this.status == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Pedido finalizado nao pode mudar de status.");
        }

        boolean invalidTransition =
                (this.status == OrderStatus.CREATED && newStatus == OrderStatus.SHIPPED)
                        || (this.status == OrderStatus.CREATED && newStatus == OrderStatus.DELIVERED)
                        || (this.status == OrderStatus.PROCESSING && newStatus == OrderStatus.CREATED)
                        || (this.status == OrderStatus.SHIPPED && newStatus == OrderStatus.CREATED)
                        || (this.status == OrderStatus.SHIPPED && newStatus == OrderStatus.PROCESSING);

        if (invalidTransition) {
            throw new IllegalStateException("Transicao de status invalida: " + this.status + " -> " + newStatus);
        }
    }

    public UUID getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getDestinationZipCode() {
        return destinationZipCode;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getSlaDeadline() {
        return slaDeadline;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
