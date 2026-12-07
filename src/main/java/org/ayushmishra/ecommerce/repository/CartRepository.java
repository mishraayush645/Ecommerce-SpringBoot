package org.ayushmishra.ecommerce.repository;

import org.ayushmishra.ecommerce.entity.CartEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<CartEntity,Long> {

 // when a user adds a product to their cart, we need to find their cart
    Optional<CartEntity> findByUserId(Long userId);
}
