package io.github.kathleenfs.hexagonalarchitectureapi.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Order {

    private final UUID id;
    private final List<OrderItem> items;
    private OrderStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Order(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Order ID must not be null");
        }

        this.id = id;
        this.items = new ArrayList<>();
        this.status = OrderStatus.CREATED;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    private Order(
            UUID id,
            List<OrderItem> items,
            OrderStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        if (id == null || items == null || status == null
                || createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Invalid order data");
        }

        this.id = id;
        this.items = new ArrayList<>(List.copyOf(items));
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Order restore(
            UUID id,
            List<OrderItem> items,
            OrderStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        return new Order(id, items, status, createdAt, updatedAt);
    }

    public void addItem(OrderItem item) {
        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException(
                    "Items can only be added to orders with CREATED status"
            );
        }

        if (item == null) {
            throw new IllegalArgumentException("Order item must not be null");
        }

        items.add(item);
        updatedAt = LocalDateTime.now();
    }

    public BigDecimal calculateTotal() {
        return items.stream()
                .map(OrderItem::calculateSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public UUID getId() {
        return id;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}