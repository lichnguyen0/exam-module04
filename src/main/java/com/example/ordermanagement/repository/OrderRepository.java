package com.example.ordermanagement.repository;

import com.example.ordermanagement.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findAll(Pageable pageable);

    @Query("""
        SELECT o FROM Order o
        WHERE o.ngayMua BETWEEN :start AND :end
    """)
    Page<Order> findByDateRange(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            Pageable pageable
    );

    @Query("""
        SELECT o FROM Order o
        ORDER BY (o.product.giaSp * o.soLuong) DESC
    """)
    Page<Order> findTopOrders(Pageable pageable);
}
