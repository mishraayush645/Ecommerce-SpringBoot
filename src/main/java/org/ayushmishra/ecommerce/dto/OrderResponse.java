package org.ayushmishra.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.ayushmishra.ecommerce.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class OrderResponse {

    private Long orderId;
    private List<OrderItemResponse> items;
    private BigDecimal totalPrice;
    private OrderStatus status;
    private LocalDateTime orderDate;
}
