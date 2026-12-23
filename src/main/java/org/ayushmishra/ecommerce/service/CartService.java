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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@Service
public class CartService {
//    private final CartEntity cart; // Entity ko inject krwane ke jarurat nhe hai
//    private final CartItemEntity cartItem; // seridhe repo se aa jayengi ye
    private final CartMapper cartMapper;

    private final CartRepository cartRepository;
    private final CartItemRepo cartItemRepo;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;


    // @Autowired
    CartService(CartMapper cartMapper, CartRepository cartRepository, CartItemRepo cartItemRepo, ProductRepository productRepository, UserRepository userRepository){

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
        CartItemEntity item = cartItemRepo.findByCartAndProductId(cart, product.getId()).orElse(null);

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

    @Transactional//(readOnly = true)
    public CartResponse getCart(Long userId) {

        CartEntity cart = cartRepository.findByUserId(userId)
                .orElse(null);

        if (cart == null) {
            return new CartResponse(
                    null,
                    new ArrayList<>(),
                    BigDecimal.ZERO
            );
        }

        return cartMapper.mapToCartResponse(cart);
    }

    @Transactional
    public CartResponse updateQuantity(Long userId, Long productId, int quantity){

        // Logic

        if(quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        CartEntity cart = cartRepository.findByUserId(userId).orElseThrow(() ->
                new RuntimeException("Cart Not Found"));

        CartItemEntity item = cartItemRepo.findByCartAndProductId(cart, productId).orElseThrow(() ->
                new RuntimeException("Product Not Found in Cart"));

        ProductEntity product = item.getProduct();

        if(quantity > product.getStock()){
            throw new RuntimeException("Insufficient Stock");

        }

        item.setQuantity(quantity);

        return cartMapper.mapToCartResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(Long userId, Long productId) {

        CartEntity cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Cart not found"));

        CartItemEntity item = cartItemRepo
                .findByCartAndProductId(cart, productId)
                .orElseThrow(() ->
                        new RuntimeException("Item not found"));

        cart.getItems().removeIf(
                cartItem -> cartItem.getId().equals(item.getId())
        );

        item.setCart(null);

        return cartMapper.mapToCartResponse(cart);
    }

    @Transactional
    public void clearCart(Long userId){
        CartEntity cart = cartRepository.findByUserId(userId).orElseThrow(() ->
                new RuntimeException("Cart Not Found"));

        cartItemRepo.deleteAll(cartItemRepo.findByCart(cart));

        cart.getItems().clear();
    }

    /*
    public BigDecimal calculateTotal(CartEntity cart){
        return cart.getItems().stream().map(item ->
                BigDecimal.valueOf(item.getProduct().getPrice()).
                multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO,BigDecimal::add);

    }

     */


}
