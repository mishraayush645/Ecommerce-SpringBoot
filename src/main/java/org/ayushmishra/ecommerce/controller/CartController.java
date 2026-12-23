package org.ayushmishra.ecommerce.controller;

import org.ayushmishra.ecommerce.dto.AddToCartRequest;
import org.ayushmishra.ecommerce.dto.CartResponse;
import org.ayushmishra.ecommerce.entity.UserEntity;
import org.ayushmishra.ecommerce.service.CartService;
import org.ayushmishra.ecommerce.service.UserService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final UserService userService;

    // Add product to cart
    @PostMapping("/items")
    public ResponseEntity<CartResponse> addToCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AddToCartRequest request) {

        Long userId = getUserId(userDetails);

        return ResponseEntity.ok(
                cartService.addToCart(userId, request)
        );
    }

    // Get user's cart
    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);

        return ResponseEntity.ok(
                cartService.getCart(userId)
        );
    }

    // Update product quantity
    @PutMapping("/items/{productId}")
    public ResponseEntity<CartResponse> updateQuantity(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long productId,
            @RequestParam int quantity) {

        Long userId = getUserId(userDetails);

        return ResponseEntity.ok(
                cartService.updateQuantity(userId, productId, quantity)
        );
    }

    // Remove a particular product
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartResponse> removeItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long productId) {

        Long userId = getUserId(userDetails);

        return ResponseEntity.ok(
                cartService.removeItem(userId, productId)
        );
    }

    // Clear entire cart
    @DeleteMapping
    public ResponseEntity<Void> clearCart(
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);

        cartService.clearCart(userId);

        return ResponseEntity.noContent().build();
    }

    // Extract database user ID using authenticated email
    private Long getUserId(UserDetails userDetails) {

        UserEntity user = userService.findByEmail(
                userDetails.getUsername()
        );

        return user.getId();
    }


}