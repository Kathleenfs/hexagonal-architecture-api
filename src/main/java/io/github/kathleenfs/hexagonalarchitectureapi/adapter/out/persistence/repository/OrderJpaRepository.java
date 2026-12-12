package io.github.kathleenfs.hexagonalarchitectureapi.adapter.out.persistence.repository;

import io.github.kathleenfs.hexagonalarchitectureapi.adapter.out.persistence.entity.OrderEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, UUID> {

    @Query(
            value = "SELECT o.id FROM OrderEntity o",
            countQuery = "SELECT COUNT(o) FROM OrderEntity o"
    )
    Page<UUID> findAllIds(Pageable pageable);

    @Query("""
            SELECT DISTINCT o
            FROM OrderEntity o
            LEFT JOIN FETCH o.items
            WHERE o.id IN :ids
            """)
    List<OrderEntity> findAllWithItemsByIds(
            @Param("ids") List<UUID> ids
    );
}