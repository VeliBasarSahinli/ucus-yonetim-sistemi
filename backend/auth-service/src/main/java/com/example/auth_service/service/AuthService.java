package com.example.auth_service.service;

import com.example.auth_service.dto.AuthResponse;
import com.example.auth_service.dto.LoginRequest;
import com.example.auth_service.dto.RegisterRequest;
import com.example.auth_service.entity.Role;
import com.example.auth_service.entity.User;
import com.example.auth_service.exception.UserAlreadyExistsException;
import com.example.auth_service.repository.UserRepository;
import com.example.auth_service.security.JwtUtil;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final com.example.auth_service.kafka.KafkaProducer kafkaProducer;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil,
            AuthenticationManager authenticationManager, UserDetailsService userDetailsService,
            com.example.auth_service.kafka.KafkaProducer kafkaProducer) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.kafkaProducer = kafkaProducer;
    }

    @SuppressWarnings("null")
    public AuthResponse register(RegisterRequest request) {
        try {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new UserAlreadyExistsException("Bu kullanıcı adı zaten mevcut: " + request.getUsername());
            }
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new UserAlreadyExistsException("Bu e-posta adresi zaten mevcut: " + request.getEmail());
            }

            User user = User.builder()
                    .username(request.getUsername())
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .role(Role.ROLE_VIEWER)
                    .build();

            userRepository.save(user);

            // Publish Event
            try {
                kafkaProducer.sendUserCreatedEvent(new com.example.auth_service.event.UserCreatedEvent(
                        user.getUsername(), user.getEmail(), user.getRole().name()));
            } catch (Exception e) {
                System.err.println("KAFKA ERROR: " + e.getMessage());
                e.printStackTrace();
            }

            UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
            String token = jwtUtil.generateToken(userDetails);
            return AuthResponse.builder().token(token).user(com.example.auth_service.dto.UserDTO.from(user)).build();
        } catch (Exception e) {
            System.err.println("REGISTER ERROR: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new com.example.auth_service.exception.UserNotFoundException(
                        "Kullanıcı bulunamadı: " + request.getUsername()));
        String token = jwtUtil.generateToken(userDetails);
        return AuthResponse.builder()
                .token(token)
                .user(com.example.auth_service.dto.UserDTO.from(user))
                .build();
    }

    public boolean validateToken(String token) {
        String username = jwtUtil.extractUsername(token);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        return jwtUtil.isTokenValid(token, userDetails);
    }
}
