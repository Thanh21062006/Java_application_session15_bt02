package com.example.bai2.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("""
            UPDATE OrderEntity o
               SET o.status = 'CANCELLED'
             WHERE o.id = :orderId
               AND o.status <> 'DELIVERED'
            """)
    int cancelFraudulentOrder(@Param("orderId") Long orderId);
}
