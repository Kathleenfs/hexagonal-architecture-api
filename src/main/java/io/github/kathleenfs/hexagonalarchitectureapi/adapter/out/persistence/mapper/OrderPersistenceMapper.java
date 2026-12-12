package io.github.kathleenfs.hexagonalarchitectureapi.adapter.out.persistence.mapper;

import io.github.kathleenfs.hexagonalarchitectureapi.adapter.out.persistence.entity.OrderEntity;
import io.github.kathleenfs.hexagonalarchitectureapi.adapter.out.persistence.entity.OrderItemEntity;
import io.github.kathleenfs.hexagonalarchitectureapi.domain.model.Order;
import io.github.kathleenfs.hexagonalarchitectureapi.domain.model.OrderItem;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderPersistenceMapper {

    public OrderEntity toEntity(Order order) {

        OrderEntity entity = new OrderEntity(
                order.getId(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );

        order.getItems().stream()
                .map(this::toItemEntity)
                .forEach(entity::addItem);

        return entity;
    }

    public Order toDomain(OrderEntity entity) {

        List<OrderItem> items = entity.getItems()
                .stream()
                .map(this::toItemDomain)
                .toList();

        return Order.restore(
                entity.getId(),
                items,
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private OrderItemEntity toItemEntity(OrderItem item) {

        return new OrderItemEntity(
                item.getId(),
                item.getProductId(),
                item.getProductName(),
                item.getQuantity(),
                item.getUnitPrice()
        );
    }

    private OrderItem toItemDomain(OrderItemEntity entity) {

        return new OrderItem(
                entity.getId(),
                entity.getProductId(),
                entity.getProductName(),
                entity.getQuantity(),
                entity.getUnitPrice()
        );
    }
}