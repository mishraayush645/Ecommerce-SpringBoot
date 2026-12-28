package org.ayushmishra.ecommerce.controller;

import lombok.RequiredArgsConstructor;
import org.ayushmishra.ecommerce.dto.OrderResponse;
import org.ayushmishra.ecommerce.service.OrderService;
import org.ayushmishra.ecommerce.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = userService
                .findByEmail(userDetails.getUsername()).getId();

        return ResponseEntity.ok(orderService.placeOrder(userId));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getMyOrders(
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = userService
                .findByEmail(userDetails.getUsername()).getId();

        return ResponseEntity.ok(orderService.getMyOrders(userId));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long orderId) {

        Long userId = userService
                .findByEmail(userDetails.getUsername()).getId();

        return ResponseEntity.ok(
                orderService.getOrderById(userId, orderId));
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long orderId) {

        Long userId = userService
                .findByEmail(userDetails.getUsername()).getId();

        return ResponseEntity.ok(
                orderService.cancelOrder(userId, orderId));
    }
}