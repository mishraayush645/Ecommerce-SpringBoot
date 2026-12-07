package org.ayushmishra.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
public class CartResponse {

    // represents the complete cart
    private Long cartId;
    private List<CartItemResponse> items;
    private BigDecimal totalPrice;
}
