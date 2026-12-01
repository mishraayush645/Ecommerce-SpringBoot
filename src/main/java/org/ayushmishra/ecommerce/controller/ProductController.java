package org.ayushmishra.ecommerce.controller;

import jakarta.validation.Valid;
import org.ayushmishra.ecommerce.dto.ProductRequest;
import org.ayushmishra.ecommerce.dto.ProductResponse;
import org.ayushmishra.ecommerce.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/products")
public class ProductController {

    ProductService productService;

    public ProductController(ProductService productService){
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest productRequest){
        ProductResponse productResponse = productService.createProduct(productRequest);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productResponse);
    }

    @GetMapping
    public List<ProductResponse> getAllProduct(){
        List<ProductResponse> productResponse = productService.getAllProducts();

        return ResponseEntity.ok(productResponse).getBody();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id){
        ProductResponse productResponse = productService.getProductById(id);
        return ResponseEntity.ok(productResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id,@Valid @RequestBody ProductRequest productRequest){
        ProductResponse productResponse = productService.updateProduct(id, productRequest);

        return ResponseEntity.ok(productResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProductById(@PathVariable Long id){

        productService.deleteProductById(id);

        return ResponseEntity.noContent().build();
    }

}
