package org.ayushmishra.ecommerce.service;

import jakarta.transaction.Transactional;
import org.ayushmishra.ecommerce.dto.AuthResponse;
import org.ayushmishra.ecommerce.dto.LoginRequest;
import org.ayushmishra.ecommerce.dto.LoginResponse;
import org.ayushmishra.ecommerce.dto.RegisterRequest;
import org.ayushmishra.ecommerce.entity.Role;
import org.ayushmishra.ecommerce.entity.UserEntity;
import org.ayushmishra.ecommerce.exception.EmailAlreadyExistsException;
import org.ayushmishra.ecommerce.exception.InvalidCredentialsException;
import org.ayushmishra.ecommerce.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request){
        if(userRepository.existsByEmail(request.getEmail())){
            throw new EmailAlreadyExistsException(
                    "Email already exists"
            );

        }
            UserEntity user = new UserEntity();

            user.setEmail(request.getEmail());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setName(request.getName());
            user.setRole(Role.USER);

            UserEntity savedUser = userRepository.save(user);

            return new AuthResponse(
                    savedUser.getId(),
                    savedUser.getName(),
                    savedUser.getEmail(),
                    savedUser.getRole().name()
            );
    }

    public LoginResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmail(request.getEmail()).orElseThrow(
                () -> new InvalidCredentialsException("Invalid email or password")
        );

        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), user.getPassword());

        if (!passwordMatches) {
            throw new InvalidCredentialsException("Invalid password");
        }

        String token = jwtService.generateToken(user.getEmail());

        return new LoginResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                token);
    }
    }

