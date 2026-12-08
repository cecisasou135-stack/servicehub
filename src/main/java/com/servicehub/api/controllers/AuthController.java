package com.servicehub.api.controllers;

import com.servicehub.api.exceptions.ApiException;
import com.servicehub.api.models.User;
import com.servicehub.api.repositories.UserRepository;
import com.servicehub.api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (userRepository.findByEmail(email).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "email-already-exists", "E-mail ja cadastrado");
        }
        User user = User.builder()
                .fullName(body.get("fullName"))
                .email(email)
                .passwordHash(passwordEncoder.encode(body.get("password")))
                .role(body.get("role"))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(userRepository.save(user));
    }

    @PostMapping("/login")
    public ResponseEntity> login(@RequestBody Map<String, String> body) {
        User user = userRepository.findByEmail(body.get("email"))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "Credenciais invalidas"));
        if (!passwordEncoder.matches(body.get("password"), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "Credenciais invalidas");
        }
        return ResponseEntity.ok(Map.of(
                "accessToken", jwtService.generateToken(user),
                "tokenType", "Bearer",
                "user", user
        ));
    }
}