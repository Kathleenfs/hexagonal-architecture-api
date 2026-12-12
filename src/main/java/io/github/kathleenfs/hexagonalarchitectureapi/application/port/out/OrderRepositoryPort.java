package io.github.kathleenfs.hexagonalarchitectureapi.application.port.out;

import io.github.kathleenfs.hexagonalarchitectureapi.application.model.PageResult;
import io.github.kathleenfs.hexagonalarchitectureapi.domain.model.Order;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepositoryPort {

    Order save(Order order);

    Optional<Order> findById(UUID id);

    PageResult<Order> findAll(int page, int size);
}