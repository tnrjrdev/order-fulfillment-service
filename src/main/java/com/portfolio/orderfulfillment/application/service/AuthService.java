package com.portfolio.orderfulfillment.application.service;

import com.portfolio.orderfulfillment.api.dto.AuthRequest;
import com.portfolio.orderfulfillment.api.dto.AuthResponse;
import com.portfolio.orderfulfillment.config.SecurityProperties;
import com.portfolio.orderfulfillment.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final SecurityProperties securityProperties;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       SecurityProperties securityProperties) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.securityProperties = securityProperties;
    }

    public AuthResponse authenticate(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        String token = jwtService.generateToken((org.springframework.security.core.userdetails.UserDetails) authentication.getPrincipal());
        return new AuthResponse(token, "Bearer", securityProperties.getAccessTokenExpirationMinutes());
    }
}
