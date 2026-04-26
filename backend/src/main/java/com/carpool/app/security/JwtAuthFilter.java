package com.carpool.app.security;

import com.carpool.app.user.AppUser;
import com.carpool.app.user.AppUserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends GenericFilter {

  private final JwtService jwtService;
  private final AppUserRepository userRepository;

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {

    HttpServletRequest req = (HttpServletRequest) request;
    String auth = req.getHeader("Authorization");

    if (auth != null && auth.startsWith("Bearer ")) {
      String token = auth.substring(7);
      try {
        Claims claims = jwtService.parse(token);
        String email = claims.getSubject();

        AppUser user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
          var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
          var authentication = new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);
          SecurityContextHolder.getContext().setAuthentication(authentication);
        }
      } catch (Exception ignored) {
      }
    }

    chain.doFilter(request, response);
  }
}