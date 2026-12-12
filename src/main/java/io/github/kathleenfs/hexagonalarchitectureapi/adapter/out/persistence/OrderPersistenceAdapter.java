package io.github.kathleenfs.hexagonalarchitectureapi.adapter.out.persistence;

import io.github.kathleenfs.hexagonalarchitectureapi.adapter.out.persistence.entity.OrderEntity;
import io.github.kathleenfs.hexagonalarchitectureapi.adapter.out.persistence.mapper.OrderPersistenceMapper;
import io.github.kathleenfs.hexagonalarchitectureapi.adapter.out.persistence.repository.OrderJpaRepository;
import io.github.kathleenfs.hexagonalarchitectureapi.application.port.out.OrderRepositoryPort;
import io.github.kathleenfs.hexagonalarchitectureapi.domain.model.Order;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class OrderPersistenceAdapter implements OrderRepositoryPort {

    private final OrderJpaRepository repository;
    private final OrderPersistenceMapper mapper;

    public OrderPersistenceAdapter(
            OrderJpaRepository repository,
            OrderPersistenceMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Order save(Order order) {
        OrderEntity entity = mapper.toEntity(order);
        OrderEntity savedEntity = repository.save(entity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}