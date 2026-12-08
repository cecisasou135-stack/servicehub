package com.servicehub.api.controllers;
import com.servicehub.api.exceptions.ApiException;
import com.servicehub.api.models.User;
import com.servicehub.api.repositories.UserRepository;
import com.servicehub.api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository repo;
    private final PasswordEncoder enc;
    private final JwtService jwt;

    @PostMapping(value = "/register")
    public ResponseEntity<User> register(@RequestBody Map<String, String> b) {
        if (repo.findByEmail(b.get("email")).isPresent()) throw new ApiException(HttpStatus.CONFLICT, "email-already-exists", "Email em uso");
        User u = User.builder().fullName(b.get("fullName")).email(b.get("email")).passwordHash(enc.encode(b.get("password"))).role(b.get("role")).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(u));
    }

    @PostMapping(value = "/login")
    public ResponseEntity> login(@RequestBody Map<String, String> b) {
        User u = repo.findByEmail(b.get("email")).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "Invalido"));
        if (!enc.matches(b.get("password"), u.getPasswordHash())) throw new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "Invalido");
        return ResponseEntity.ok(Map.of("accessToken", jwt.generateToken(u), "tokenType", "Bearer", "user", u));
    }
}