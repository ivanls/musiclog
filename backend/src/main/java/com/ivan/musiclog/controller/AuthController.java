package com.ivan.musiclog.controller;

import com.ivan.musiclog.dto.*;
import com.ivan.musiclog.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/test")
    public String test() {
        return "Autenticado correctamente";
    }

    @PostMapping("/register")
    public AuthResponse registerUser(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserResponse me() {
        return authService.getCurrentUser();
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMe() {
        authService.deleteCurrentUser();
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/me/password")
    public ResponseEntity<Void> changeCurrentPassword(
            @Valid
            @RequestBody ChangePasswordRequest request){
        authService.changeCurrentPassword(request);
        return ResponseEntity.noContent().build();
    }
}