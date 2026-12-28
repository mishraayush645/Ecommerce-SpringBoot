package org.ayushmishra.ecommerce.service;

import jakarta.transaction.Transactional;
import org.ayushmishra.ecommerce.dto.OrderItemResponse;
import org.ayushmishra.ecommerce.dto.OrderResponse;
import org.ayushmishra.ecommerce.entity.*;
import org.ayushmishra.ecommerce.mapper.OrderMapper;
import org.ayushmishra.ecommerce.repository.CartRepository;
import org.ayushmishra.ecommerce.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private OrderRepository orderRepository;
    private OrderStatus orderStatus;
    private CartRepository cartRepository;
    //private CartEntity cartEntity;
    private OrderMapper orderMapper;


    OrderService(OrderRepository orderRepository){
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse placeOrder(Long userId){

        // 1. Fetch user's cart
        CartEntity cart = cartRepository.findByUserId(userId).
                orElseThrow( () -> new RuntimeException("Cart Not Found"));

        // 2. checking whether cart is empty or not
        if(cart.getItems().isEmpty()){
            throw new RuntimeException("Cannot place order with an empty cart");
        }

        // 3. create order
        OrderEntity order = new OrderEntity();
        order.setUser(cart.getUser());
        order.setStatus(OrderStatus.PLACED);
        order.setOrderDate(LocalDateTime.now());

        List<OrderItemEntity> orderItems = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;

        // 4. Convert cart items into order items
        for (CartItemEntity cartItem : cart.getItems()) {

            OrderItemEntity orderItem = new OrderItemEntity();

            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());

            // Store price snapshot
            BigDecimal price = BigDecimal.valueOf(
                    cartItem.getProduct().getPrice()
            );

            orderItem.setPrice(price);

            orderItems.add(orderItem);

            // Calculate total
            BigDecimal subtotal = price.multiply(
                    BigDecimal.valueOf(cartItem.getQuantity())
            );

            totalPrice = totalPrice.add(subtotal);
        }

        // 5. Set order details
        order.setItems(orderItems);
        order.setTotalPrice(totalPrice);

        // 6. Save order (cascade saves order items)
        OrderEntity savedOrder = orderRepository.save(order);

        // 7. Clear cart
        cart.getItems().clear();

        return orderMapper.mapToOrderResponse(savedOrder);
    }

    @Transactional// (readOnly = true)
    public List<OrderResponse> getMyOrders(Long userId) {

        List<OrderEntity> orders = orderRepository.findByUserId(userId);

        return orders.stream()
                .map(orderMapper::mapToOrderResponse)
                .toList();
    }

    @Transactional//(readOnly = true)
    public OrderResponse getOrderById(Long userId, Long orderId) {

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to access this order");
        }

        return orderMapper.mapToOrderResponse(order);
    }

    @Transactional
    public OrderResponse cancelOrder(Long userId, Long orderId) {

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to cancel this order");
        }

        if (order.getStatus() == OrderStatus.SHIPPED ||
                order.getStatus() == OrderStatus.DELIVERED ||
                order.getStatus() == OrderStatus.CANCELLED) {

            throw new RuntimeException("Order cannot be cancelled");
        }

        order.setStatus(OrderStatus.CANCELLED);

        return orderMapper.mapToOrderResponse(order);
    }

}
