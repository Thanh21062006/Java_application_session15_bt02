package com.example.bai2.order;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class OrderRepositoryTests {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void cancelFraudulentOrderUpdatesProcessingOrderOnly() {
        Order processingOrder = orderRepository.save(new Order(Order.PROCESSING));
        Order deliveredOrder = orderRepository.save(new Order(Order.DELIVERED));

        int updatedProcessing = orderRepository.cancelFraudulentOrder(processingOrder.getId());
        int updatedDelivered = orderRepository.cancelFraudulentOrder(deliveredOrder.getId());

        assertThat(updatedProcessing).isEqualTo(1);
        assertThat(updatedDelivered).isZero();
        assertThat(orderRepository.findById(processingOrder.getId()))
                .get()
                .extracting(Order::getStatus)
                .isEqualTo(Order.CANCELLED);
        assertThat(orderRepository.findById(deliveredOrder.getId()))
                .get()
                .extracting(Order::getStatus)
                .isEqualTo(Order.DELIVERED);
    }
}
