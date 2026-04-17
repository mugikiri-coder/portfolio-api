package com.protfolio.api.demo.user;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.protfolio.api.demo.security.JwtService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class UserController {
    
    private final UserService service;
    private final JwtService jwtService;

    public UserController(UserService service, JwtService jwtService) {
        this.service = service;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.registerUser(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> signIn(@RequestBody LoginUserRequest request) {

        UserResponse user = service.authenticateUser(request);
        String token = jwtService.generateToken(request.email());

        return ResponseEntity.ok(new LoginResponse(token));
    }
    
}
