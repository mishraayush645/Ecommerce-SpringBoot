package org.ayushmishra.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse { // consider this as RegisterResponse

    private Long id;
    private String name;
    private String email;
    private String role;
}
