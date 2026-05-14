package com.example.bai2.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public void cancelFraudulentOrder(Long orderId) {
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("orderId phải là số nguyên dương");
        }

        int updatedRows = orderRepository.cancelFraudulentOrder(orderId);
        if (updatedRows == 1) {
            return;
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderCancellationException("Không tìm thấy đơn hàng"));

        if (Order.DELIVERED.equals(order.getStatus())) {
            throw new OrderCancellationException("Không thể hủy đơn hàng đã giao thành công");
        }

        throw new OrderCancellationException("Không thể hủy đơn hàng ở trạng thái hiện tại");
    }
}
