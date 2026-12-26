package com.doj0.e_commerce_api.order.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.common.dto.response.ApiResponse;
import com.doj0.e_commerce_api.order.dto.request.OrderSearchRequest;
import com.doj0.e_commerce_api.order.dto.request.UpdateOrderStatusRequest;
import com.doj0.e_commerce_api.order.dto.response.OrderResponse;
import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.order.mapper.OrderMapper;
import com.doj0.e_commerce_api.order.service.AdminOrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminOrderController {

    private final AdminOrderService adminOrderService;
    private final OrderMapper orderMapper;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getOrders(
        @Valid @ModelAttribute OrderSearchRequest req
    ) {
        Page<OrderResponse> response = adminOrderService
            .getOrders(req)
            .map(orderMapper::toResponse);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Orders retrieved successfully",
                response
            )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
        @PathVariable UUID id
    ) {
        Order order = adminOrderService.getOrderById(id);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Order retrieved successfully",
                orderMapper.toResponse(order)
            )
        );
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
        @PathVariable UUID id
    ) {
        Order order = adminOrderService.cancelOrder(id);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Order cancelled successfully",
                orderMapper.toResponse(order)
            )
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateOrderStatusRequest req
    ) {
        Order order = adminOrderService.updateOrderStatus(id, req);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Order status updated successfully",
                orderMapper.toResponse(order)
            )
        );
    }
}
