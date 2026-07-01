package com.flipkart.freshtrack.controller;

import com.flipkart.freshtrack.dto.AuthDtos.CurrentUserResponse;
import com.flipkart.freshtrack.dto.AuthDtos.LoginRequest;
import com.flipkart.freshtrack.dto.AuthDtos.LoginResponse;
import com.flipkart.freshtrack.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
            
        System.out.println("===== LOGIN CONTROLLER CALLED =====");

        return authService.login(request);
    }

    @GetMapping("/me")
    public CurrentUserResponse me() {
        return authService.me();
    }
}
