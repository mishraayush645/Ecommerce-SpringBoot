package org.ayushmishra.ecommerce.service;

import jakarta.transaction.Transactional;
import org.ayushmishra.ecommerce.dto.AddToCartRequest;
import org.ayushmishra.ecommerce.dto.CartResponse;
import org.ayushmishra.ecommerce.entity.CartEntity;
import org.ayushmishra.ecommerce.entity.CartItemEntity;
import org.ayushmishra.ecommerce.entity.ProductEntity;
import org.ayushmishra.ecommerce.entity.UserEntity;
import org.ayushmishra.ecommerce.exception.ProductNotFoundException;
import org.ayushmishra.ecommerce.mapper.CartMapper;
import org.ayushmishra.ecommerce.repository.CartItemRepo;
import org.ayushmishra.ecommerce.repository.CartRepository;
import org.ayushmishra.ecommerce.repository.ProductRepository;
import org.ayushmishra.ecommerce.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class CartService {
    private final CartEntity cart;
    private final CartItemEntity cartItem;
    private final CartMapper cartMapper;

    private final CartRepository cartRepository;
    private final CartItemRepo cartItemRepo;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;


    CartService(CartEntity cart, CartItemEntity cartItem, CartMapper cartMapper, CartRepository cartRepository, CartItemRepo cartItemRepo, ProductRepository productRepository, UserRepository userRepository){
        this.cart = cart;
        this.cartItem = cartItem;
        this.cartMapper = cartMapper;
        this.cartRepository = cartRepository;
        this.cartItemRepo = cartItemRepo;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CartResponse addToCart(Long userId, AddToCartRequest request){
        // 1. find the user
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new
                                   RuntimeException("User Not Found")); // make a new exception UserNotFoundException

        // 2.find the product
        ProductEntity product = productRepository.findById(request.getProductId()).orElseThrow(()->new
                ProductNotFoundException("Product NotFound"));

        // 3. find existing cart or create new cart
        CartEntity cart = cartRepository.findByUserId(userId).
                orElseGet(()->{
                    CartEntity newCart = new CartEntity();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        // 4.check if product already exists in cart
        CartItemEntity item = cartItemRepo.findByCartAndProduct(cart.getId(), product.getId()).orElse(null);

        // 5.update quantity or create new item
        if(item != null){
            item.setQuantity(item.getQuantity() + request.getQuantity());
        }else{
            item = new CartItemEntity();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(request.getQuantity());
        }

        cartItemRepo.save(item);

        // 6. save and return an updates cart

        return cartMapper.mapToCartResponse(cart);


    }
}
