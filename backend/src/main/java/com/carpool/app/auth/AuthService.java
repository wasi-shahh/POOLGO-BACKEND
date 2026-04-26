package com.carpool.app.auth;

import com.carpool.app.auth.dto.AuthResponse;
import com.carpool.app.auth.dto.LoginRequest;
import com.carpool.app.auth.dto.RegisterRequest;
import com.carpool.app.security.JwtService;
import com.carpool.app.user.AppUser;
import com.carpool.app.user.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final AppUserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthResponse register(RegisterRequest req) {
    userRepository.findByEmail(req.getEmail()).ifPresent(u -> {
      throw new RuntimeException("Email already registered");
    });

    AppUser user = AppUser.builder()
      .fullName(req.getFullName())
      .email(req.getEmail())
      .passwordHash(passwordEncoder.encode(req.getPassword()))
      .role(req.getRole())
      .createdAt(LocalDateTime.now())
      .build();

    userRepository.save(user);
    return new AuthResponse(jwtService.generateToken(user));
  }

  public AuthResponse login(LoginRequest req) {
    AppUser user = userRepository.findByEmail(req.getEmail())
      .orElseThrow(() -> new RuntimeException("Invalid credentials"));

    if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
      throw new RuntimeException("Invalid credentials");
    }

    return new AuthResponse(jwtService.generateToken(user));
  }
}