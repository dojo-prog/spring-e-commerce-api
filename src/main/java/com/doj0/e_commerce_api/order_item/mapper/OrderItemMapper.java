package com.doj0.e_commerce_api.order_item.mapper;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.order.mapper.OrderMapper;
import com.doj0.e_commerce_api.order_item.dto.request.CreateOrderItemRequest;
import com.doj0.e_commerce_api.order_item.dto.request.UpdateOrderItemRequest;
import com.doj0.e_commerce_api.order_item.dto.response.OrderItemResponse;
import com.doj0.e_commerce_api.order_item.entity.OrderItem;
import com.doj0.e_commerce_api.product.entity.Product;
import com.doj0.e_commerce_api.product.mapper.ProductMapper;

@Component
public class OrderItemMapper {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;

    public OrderItemMapper(OrderMapper orderMapper, ProductMapper productMapper) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
    }

    public OrderItem toEntity(
        CreateOrderItemRequest dto,
        Order order,
        Product product
    ) {
        OrderItem orderItem = new OrderItem();

        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setProductName(dto.getProductName() != null ? dto.getProductName().trim() : null);
        orderItem.setSku(dto.getSku() != null ? dto.getSku().trim() : null);
        orderItem.setUnitPrice(dto.getUnitPrice());
        orderItem.setQuantity(dto.getQuantity());
        orderItem.setLineTotal(dto.getLineTotal());

        return orderItem;
    }

    public void updateEntity(
        UpdateOrderItemRequest dto,
        OrderItem orderItem,
        Product product
    ) {
        orderItem.setProduct(product);
        orderItem.setProductName(dto.getProductName() != null ? dto.getProductName().trim() : null);
        orderItem.setSku(dto.getSku() != null ? dto.getSku().trim() : null);
        orderItem.setUnitPrice(dto.getUnitPrice());
        orderItem.setQuantity(dto.getQuantity());
        orderItem.setLineTotal(dto.getLineTotal());
    }

    public OrderItemResponse toResponse(
        OrderItem orderItem
    ) {
        if (orderItem == null) return null;

        OrderItemResponse res = new OrderItemResponse();

        res.setId(orderItem.getId());
        res.setOrder(orderMapper.toReference(orderItem.getOrder()));
        res.setProduct(productMapper.toReference(orderItem.getProduct()));
        res.setProductName(orderItem.getProductName());
        res.setSku(orderItem.getSku());
        res.setUnitPrice(orderItem.getUnitPrice());
        res.setQuantity(orderItem.getQuantity());
        res.setLineTotal(orderItem.getLineTotal());

        return res;
    }
}
