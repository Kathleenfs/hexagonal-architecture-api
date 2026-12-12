package io.github.kathleenfs.hexagonalarchitectureapi.application.port.out;

import io.github.kathleenfs.hexagonalarchitectureapi.domain.model.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepositoryPort {

    Order save(Order order);

    Optional<Order> findById(UUID id);

    List<Order> findAll();

}