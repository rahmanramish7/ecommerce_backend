package com.ecommerce.api.service;

import com.ecommerce.api.entity.*;
import com.ecommerce.api.enums.OrderStatus;
import com.ecommerce.api.enums.ProductStatus;
import com.ecommerce.api.exception.BusinessException;
import com.ecommerce.api.exception.ResourceNotFoundException;
import com.ecommerce.api.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AdminService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public AdminService(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    // -----------------------------
    // Category
    // -----------------------------
    public void createCategory(String name) {
        Category category = new Category();
        category.setName(name);
        categoryRepository.save(category);
    }

    public void toggleCategory(Long categoryId, boolean active) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found")
                );
        category.setActive(active);
        categoryRepository.save(category);
    }

    // -----------------------------
    // Product
    // -----------------------------
    public void createProduct(
            String name,
            String description,
            double price,
            int stock,
            Long categoryId
    ) {
        Category category = categoryRepository.findByIdAndActiveTrue(categoryId)
                .orElseThrow(() ->
                        new BusinessException("Category is inactive or not found")
                );

        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);
        product.setCategory(category);
        product.setStatus(ProductStatus.ACTIVE);

        productRepository.save(product);
    }

    public void toggleProduct(Long productId, ProductStatus status) {
        Product product = productRepository.findByIdAndDeletedFalse(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found")
                );
        product.setStatus(status);
        productRepository.save(product);
    }

    // -----------------------------
    // Order Status
    // -----------------------------
    public void updateOrderStatus(Long orderId, OrderStatus status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found")
                );

        // Simple rule enforcement
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("Cancelled order cannot be updated");
        }

        order.setStatus(status);
        orderRepository.save(order);
    }
}
