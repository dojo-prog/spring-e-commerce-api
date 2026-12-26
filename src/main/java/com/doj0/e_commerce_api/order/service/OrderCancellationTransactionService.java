package com.doj0.e_commerce_api.order.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.common.exception.custom.order.OrderCannotBeCancelledException;
import com.doj0.e_commerce_api.common.exception.custom.order.OrderNotFoundException;
import com.doj0.e_commerce_api.inventory.dto.request.UpdateInventoryRequest;
import com.doj0.e_commerce_api.inventory.service.AdminInventoryService;
import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.order.enums.OrderStatus;
import com.doj0.e_commerce_api.order.repository.OrderRepository;
import com.doj0.e_commerce_api.order.validation.OrderValidator;
import com.doj0.e_commerce_api.order_item.entity.OrderItem;
import com.doj0.e_commerce_api.order_item.repository.OrderItemRepository;
import com.doj0.e_commerce_api.payment.entity.Payment;
import com.doj0.e_commerce_api.payment.enums.PaymentStatus;
import com.doj0.e_commerce_api.payment.repository.PaymentRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderCancellationTransactionService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;

    private final AdminInventoryService adminInventoryService;

    private final OrderValidator orderValidator;

    @Transactional
    public CancellationContext prepareCancellation(UUID orderId) {
        Order order = orderRepository
            .findByIdForUpdate(orderId)
            .orElseThrow(() ->
                new OrderNotFoundException("Order not found")
            );

        if (order.getStatus() == OrderStatus.CANCELLED) {
            return new CancellationContext(
                order.getId(),
                null,
                false
            );
        }

        Payment payment = paymentRepository
            .findByOrderIdForUpdate(orderId)
            .orElse(null);

        if (order.getStatus() == OrderStatus.CANCELLATION_PENDING) {
            return preparePendingCancellation(order, payment);
        }

        if (!isCancellableStatus(order.getStatus())) {
            throw new OrderCannotBeCancelledException(
                "Order cannot be cancelled from status " +
                order.getStatus()
            );
        }

        if (payment != null &&
            payment.getStatus() == PaymentStatus.SUCCESS
        ) {
            orderValidator.validateStatusTransition(
                order.getStatus(),
                OrderStatus.CANCELLATION_PENDING
            );

            order.setStatus(OrderStatus.CANCELLATION_PENDING);

            return new CancellationContext(
                order.getId(),
                payment.getId(),
                true
            );
        }

        return new CancellationContext(
            order.getId(),
            payment != null ? payment.getId() : null,
            false
        );
    }

    @Transactional
    public Order completeCancellation(
        CancellationContext ctx
    ) {
        Order order = orderRepository
            .findByIdForUpdate(ctx.orderId())
            .orElseThrow(() ->
                new OrderNotFoundException("Order not found")
            );

        if (order.getStatus() == OrderStatus.CANCELLED) {
            return order;
        }

        Payment payment = paymentRepository
            .findByOrderIdForUpdate(ctx.orderId())
            .orElse(null);

        if (order.getStatus() == OrderStatus.CANCELLATION_PENDING) {
            if (payment == null ||
                payment.getStatus() != PaymentStatus.REFUNDED
            ) {
                throw new OrderCannotBeCancelledException(
                    "Order cannot be cancelled because refund has not completed"
                );
            }

            orderValidator.validateStatusTransition(
                OrderStatus.CANCELLATION_PENDING,
                OrderStatus.CANCELLED
            );
        } else {
            if (!isCancellableStatus(order.getStatus())) {
                throw new OrderCannotBeCancelledException(
                    "Order cannot be cancelled from status " +
                    order.getStatus()
                );
            }

            if (payment != null &&
                payment.getStatus() == PaymentStatus.SUCCESS
            ) {
                throw new OrderCannotBeCancelledException(
                    "Order payment completed during cancellation; retry cancellation"
                );
            }

            orderValidator.validateStatusTransition(
                order.getStatus(),
                OrderStatus.CANCELLED
            );
        }

        moveReservedInventoryToStock(order);

        order.setStatus(OrderStatus.CANCELLED);

        return order;
    }

    private CancellationContext preparePendingCancellation(
        Order order,
        Payment payment
    ) {
        if (payment == null) {
            throw new OrderCannotBeCancelledException(
                "Order has no payment to refund"
            );
        }

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return new CancellationContext(
                order.getId(),
                payment.getId(),
                true
            );
        }

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            return new CancellationContext(
                order.getId(),
                payment.getId(),
                false
            );
        }

        throw new OrderCannotBeCancelledException(
            "Order payment is not in a refundable state"
        );
    }

    private boolean isCancellableStatus(OrderStatus status) {
        return switch (status) {
            case PENDING_PAYMENT,
                 PAYMENT_FAILED,
                 PAID,
                 PROCESSING -> true;
            default -> false;
        };
    }

    private void moveReservedInventoryToStock(Order order) {
        List<OrderItem> orderItems =
            orderItemRepository.findByOrderId(order.getId());

        for (OrderItem orderItem : orderItems) {
            if (orderItem.getProduct() == null ||
                orderItem.getProduct().getInventory() == null
            ) {
                continue;
            }

            UpdateInventoryRequest inventoryReq =
                new UpdateInventoryRequest();

            inventoryReq.setQuantity(orderItem.getQuantity());
            inventoryReq.setReferenceId(order.getOrderNumber());
            inventoryReq.setReason("Order cancelled");

            adminInventoryService.moveReservationToStock(
                orderItem.getProduct().getInventory().getId(),
                inventoryReq
            );
        }
    }

    public record CancellationContext(
        UUID orderId,
        UUID paymentId,
        boolean requiresRefund
    ) {}
}
