package org.ayushmishra.ecommerce.mapper;

import org.ayushmishra.ecommerce.dto.CartItemResponse;
import org.ayushmishra.ecommerce.dto.CartResponse;
import org.ayushmishra.ecommerce.entity.CartEntity;
import org.ayushmishra.ecommerce.entity.CartItemEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CartMapper {
    public CartItemResponse mapToCartItemResponse(CartItemEntity item) {

        BigDecimal price = BigDecimal.valueOf(
                item.getProduct().getPrice()
        );

        BigDecimal subtotal = price.multiply(
                BigDecimal.valueOf(item.getQuantity())
        );

        return new CartItemResponse(
                item.getProduct().getId(),
                item.getProduct().getName(),
                price,
                item.getQuantity(),
                subtotal
        );
    }

    public CartResponse mapToCartResponse(CartEntity cart) {

        List<CartItemResponse> items = cart.getItems()
                .stream()
                .map(this::mapToCartItemResponse)
                .toList();

        BigDecimal totalPrice = items.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
                cart.getId(),
                items,
                totalPrice
        );
    }
}
