package com.doj0.e_commerce_api.order.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.common.exception.custom.order.OrderNotFoundException;
import com.doj0.e_commerce_api.order.dto.request.OrderSearchRequest;
import com.doj0.e_commerce_api.order.dto.request.UpdateOrderRequest;
import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.order.mapper.OrderMapper;
import com.doj0.e_commerce_api.order.repository.OrderRepository;
import com.doj0.e_commerce_api.order.specification.OrderSpecification;
import com.doj0.e_commerce_api.order.validation.OrderValidator;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminOrderService {

    private final OrderRepository orderRepository;

    private final OrderMapper orderMapper;
    private final OrderValidator orderValidator;

    public Page<Order> getOrders(
        OrderSearchRequest req
    ) {
        Specification<Order> spec =
            (root, query, cb) -> cb.conjunction();

        if (req.getOrderNumber() != null) {
            spec = spec.and(
                OrderSpecification.hasOrderNumber(req.getOrderNumber())
            );
        }

        if (req.getUserId() != null) {
            spec = spec.and(
                OrderSpecification.hasUser(req.getUserId())
            );
        }

        if (req.getStatus() != null) {
            spec = spec.and(
                OrderSpecification.hasStatus(req.getStatus())
            );
        }

        if (req.getMinTotalAmount() != null) {
            spec = spec.and(
                OrderSpecification.minTotalAmount(
                    req.getMinTotalAmount()
                )
            );
        }

        if (req.getMaxTotalAmount() != null) {
            spec = spec.and(
                OrderSpecification.maxTotalAmount(
                    req.getMaxTotalAmount()
                )
            );
        }

        if (req.getCreatedFrom() != null) {
            spec = spec.and(
                OrderSpecification.createdFrom(req.getCreatedFrom())
            );
        }

        if (req.getCreatedTo() != null) {
            spec = spec.and(
                OrderSpecification.createdTo(req.getCreatedTo())
            );
        }

        Pageable pageable = PageRequest.of(
            req.getPage(),
            req.getSize(),
            Sort.by(
                req.getDirection(),
                req.getSortBy().getField()
            )
        );

        return orderRepository.findAll(spec, pageable);
    }

    public Order getOrderById(UUID id) {
        return orderRepository.findById(id)
            .orElseThrow(() ->
                new OrderNotFoundException("Order not found")
            );
    }

    @Transactional
    public Order updateOrder(
        UUID id,
        UpdateOrderRequest req
    ) {
        Order order = orderRepository.findByIdForUpdate(id)
            .orElseThrow(() ->
                new OrderNotFoundException("Order not found")
            );

        orderValidator.validateStatusTransition(
            order.getStatus(),
            req.getStatus()
        );

        orderMapper.updateEntity(req, order);

        return order;
    }        
}
