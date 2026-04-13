package com.portfolio.orderfulfillment.application.exception;

import java.util.UUID;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(UUID id) {
        super("Pedido nao encontrado para o id: " + id);
    }
}
