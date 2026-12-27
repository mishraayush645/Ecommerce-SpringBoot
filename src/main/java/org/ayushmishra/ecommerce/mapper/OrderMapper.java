package org.ayushmishra.ecommerce.mapper;

import org.ayushmishra.ecommerce.dto.OrderItemResponse;
import org.ayushmishra.ecommerce.dto.OrderResponse;
import org.ayushmishra.ecommerce.entity.OrderEntity;
import org.ayushmishra.ecommerce.entity.OrderItemEntity;

import java.math.BigDecimal;
import java.util.List;

public class OrderMapper {
    public OrderItemResponse mapToOrderItemResponse(OrderItemEntity item) {

        BigDecimal subtotal = item.getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

        return new OrderItemResponse(
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getPrice(),
                subtotal
        );
    }

    public OrderResponse mapToOrderResponse(OrderEntity order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(this::mapToOrderItemResponse)
                .toList();

        return new OrderResponse(
                order.getId(),
                items,
                order.getTotalPrice(),
                order.getStatus(),
                order.getOrderDate()
        );
    }
}
