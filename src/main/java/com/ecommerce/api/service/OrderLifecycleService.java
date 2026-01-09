package com.ecommerce.api.service;

import com.ecommerce.api.entity.*;
import com.ecommerce.api.enums.OrderStatus;
import com.ecommerce.api.exception.BusinessException;
import com.ecommerce.api.exception.ResourceNotFoundException;
import com.ecommerce.api.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class OrderLifecycleService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    public OrderLifecycleService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductRepository productRepository
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
    }

    // -----------------------------
    // USER: Cancel Order
    // -----------------------------
    public void cancelOrder(Long orderId, User user) {

        Order order = orderRepository
                .findByIdAndUser(orderId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found")
                );

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("Order already cancelled");
        }

        if (order.getStatus() == OrderStatus.SHIPPED ||
            order.getStatus() == OrderStatus.DELIVERED) {
            throw new BusinessException(
                    "Order cannot be cancelled after shipping"
            );
        }

        // Restore stock
        restoreStock(order);

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    // -----------------------------
    // USER: Return Order
    // -----------------------------
    public void returnOrder(Long orderId, User user) {

        Order order = orderRepository
                .findByIdAndUser(orderId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found")
                );

        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new BusinessException(
                    "Only delivered orders can be returned"
            );
        }

        long days =
                ChronoUnit.DAYS.between(
                        order.getCreatedAt(),
                        LocalDateTime.now()
                );

        if (days > 7) {
            throw new BusinessException(
                    "Return window expired"
            );
        }

        // Restore stock
        restoreStock(order);

        order.setStatus(OrderStatus.RETURNED);
        orderRepository.save(order);
    }

    // -----------------------------
    // Stock restoration
    // -----------------------------
    private void restoreStock(Order order) {

        List<OrderItem> items =
                orderItemRepository.findAllByOrder(order);

        for (OrderItem item : items) {

            Product product = productRepository
                    .findByIdAndDeletedFalse(item.getProductId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Product not found during stock restore"
                            )
                    );

            product.setStock(
                    product.getStock() + item.getQuantity()
            );

            productRepository.save(product);
        }
    }
}
