package com.ecommerce.api.controller;

import com.ecommerce.api.dto.request.*;
import com.ecommerce.api.dto.response.MessageResponse;
import com.ecommerce.api.enums.OrderStatus;
import com.ecommerce.api.enums.ProductStatus;
import com.ecommerce.api.service.AdminService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // -----------------------------
    // Category APIs
    // -----------------------------
    @PostMapping("/categories")
    public MessageResponse createCategory(
            @RequestBody CategoryRequest request
    ) {
        adminService.createCategory(request.getName());
        return new MessageResponse("Category created");
    }

    @PutMapping("/categories/{id}")
    public MessageResponse toggleCategory(
            @PathVariable Long id,
            @RequestParam boolean active
    ) {
        adminService.toggleCategory(id, active);
        return new MessageResponse("Category updated");
    }

    // -----------------------------
    // Product APIs
    // -----------------------------
    @PostMapping("/products")
    public MessageResponse createProduct(
            @RequestBody ProductRequest request
    ) {
        adminService.createProduct(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getStock(),
                request.getCategoryId()
        );
        return new MessageResponse("Product created");
    }

    @PutMapping("/products/{id}")
    public MessageResponse toggleProduct(
            @PathVariable Long id,
            @RequestParam ProductStatus status
    ) {
        adminService.toggleProduct(id, status);
        return new MessageResponse("Product status updated");
    }

    // -----------------------------
    // Order APIs
    // -----------------------------
    @PutMapping("/orders/{id}/status")
    public MessageResponse updateOrderStatus(
            @PathVariable Long id,
            @RequestBody OrderStatusUpdateRequest request
    ) {
        adminService.updateOrderStatus(
                id,
                OrderStatus.valueOf(request.getStatus())
        );
        return new MessageResponse("Order status updated");
    }
}

