package com.doj0.e_commerce_api.order.mapper;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.order.dto.request.CreateOrderRequest;
import com.doj0.e_commerce_api.order.dto.request.UpdateOrderRequest;
import com.doj0.e_commerce_api.order.dto.response.OrderReference;
import com.doj0.e_commerce_api.order.dto.response.OrderResponse;
import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.user.entity.User;
import com.doj0.e_commerce_api.user.mapper.UserMapper;

@Component
public class OrderMapper {

    private final UserMapper userMapper;

    public OrderMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public Order toEntity(
        CreateOrderRequest dto,
        User user
    ) {
        Order order = new Order();

        order.setUser(user);
        order.setShippingAddressSnapshot(dto.getShippingAddressSnapshot());

        if (dto.getShippingFee() != null) {
            order.setShippingFee(dto.getShippingFee());
        }

        if (dto.getDiscountAmount() != null) {
            order.setDiscountAmount(dto.getDiscountAmount());
        }

        return order;
    }

    public void updateEntity(
        UpdateOrderRequest dto,
        Order order
    ) {
        order.setStatus(dto.getStatus());
        order.setShippingAddressSnapshot(dto.getShippingAddressSnapshot());
        order.setShippingFee(dto.getShippingFee());
        order.setDiscountAmount(dto.getDiscountAmount());
    }

    public OrderResponse toResponse(
        Order order
    ) {
        if (order == null) return null;

        OrderResponse res = new OrderResponse();

        res.setId(order.getId());
        res.setOrderNumber(order.getOrderNumber());
        res.setUser(userMapper.toReference(order.getUser()));
        res.setStatus(order.getStatus());
        res.setSubtotal(order.getSubtotal());
        res.setDiscountAmount(order.getDiscountAmount());
        res.setShippingFee(order.getShippingFee());
        res.setTotalAmount(order.getTotalAmount());
        res.setShippingAddressSnapshot(order.getShippingAddressSnapshot());
        res.setCreatedAt(order.getCreatedAt());
        res.setUpdatedAt(order.getUpdatedAt());

        return res;
    }

    public OrderReference toReference(
        Order order
    ) {
        if (order == null) return null;

        OrderReference ref = new OrderReference();

        ref.setId(order.getId());
        ref.setOrderNumber(order.getOrderNumber());

        return ref;
    }
}
