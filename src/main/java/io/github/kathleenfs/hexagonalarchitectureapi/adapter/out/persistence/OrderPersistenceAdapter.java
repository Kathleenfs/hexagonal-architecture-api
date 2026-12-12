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
import io.github.kathleenfs.hexagonalarchitectureapi.application.model.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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
    public PageResult<Order> findAll(int page, int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
                        .and(Sort.by(Sort.Direction.ASC, "id"))
        );

        Page<UUID> orderIds = repository.findAllIds(pageable);

        if (orderIds.isEmpty()) {
            return new PageResult<>(
                    List.of(),
                    page,
                    size,
                    orderIds.getTotalElements(),
                    orderIds.getTotalPages()
            );
        }

        Map<UUID, OrderEntity> ordersById = repository
                .findAllWithItemsByIds(orderIds.getContent())
                .stream()
                .collect(Collectors.toMap(
                        OrderEntity::getId,
                        Function.identity()
                ));

        List<Order> orders = orderIds.getContent()
                .stream()
                .map(ordersById::get)
                .map(mapper::toDomain)
                .toList();

        return new PageResult<>(
                orders,
                page,
                size,
                orderIds.getTotalElements(),
                orderIds.getTotalPages()
        );
    }
}