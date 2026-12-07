package org.ayushmishra.ecommerce.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class AddToCartRequest {

    // client sends this when adding a product

    @NotNull
    private Long productId;

    @Positive
    private int quantity;
}
