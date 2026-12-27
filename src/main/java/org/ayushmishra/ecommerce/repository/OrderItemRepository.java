package org.ayushmishra.ecommerce.repository;

import org.ayushmishra.ecommerce.entity.OrderItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItemEntity,Long>
{

}
