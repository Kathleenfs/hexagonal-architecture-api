package io.github.kathleenfs.hexagonalarchitectureapi.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public class OrderItem {

    private final UUID productId;
    private final String productName;
    private final Integer quantity;
    private final BigDecimal unitPrice;

    private final UUID id;

    public OrderItem(
            UUID productId,
            String productName,
            Integer quantity,
            BigDecimal unitPrice
    ) {
        this(UUID.randomUUID(), productId, productName, quantity, unitPrice);
    }

    public OrderItem(
            UUID id,
            UUID productId,
            String productName,
            Integer quantity,
            BigDecimal unitPrice
    ) {
        if (id == null) {
            throw new IllegalArgumentException("Order item ID must not be null");
        }

        validateProductId(productId);
        validateProductName(productName);
        validateQuantity(quantity);
        validateUnitPrice(unitPrice);

        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public BigDecimal calculateSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    private void validateProductId(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID must not be null");
        }
    }

    private void validateProductName(String productName) {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank");
        }
    }

    private void validateQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
    }

    private void validateUnitPrice(BigDecimal unitPrice) {
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than zero");
        }
    }

    public UUID getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public UUID getId() { return id; }
}