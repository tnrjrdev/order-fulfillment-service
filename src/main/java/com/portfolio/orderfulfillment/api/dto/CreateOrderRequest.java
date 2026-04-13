package com.portfolio.orderfulfillment.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateOrderRequest(
        @NotBlank String customerId,
        @NotBlank
        @Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP deve estar no formato 99999-999")
        String destinationZipCode,
        @NotNull
        @DecimalMin(value = "0.01", message = "Valor total deve ser maior que zero")
        BigDecimal totalAmount,
        @NotNull
        @Future(message = "Prazo de SLA deve estar no futuro")
        LocalDateTime slaDeadline
) {
}
