package org.ayushmishra.ecommerce.repository;

import org.ayushmishra.ecommerce.entity.CartEntity;
import org.ayushmishra.ecommerce.entity.CartItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepo extends JpaRepository<CartItemEntity,Long> {

    List<CartItemEntity> findByCartId(Long cartId);

    Optional<CartItemEntity> findByCartAndProductId(CartEntity cart, Long productId);

    List<CartItemEntity> findByCart(CartEntity cart);


}
