package com.example.shorturlbackend.controller;

import com.example.shorturlbackend.dto.LoginRequest;
import com.example.shorturlbackend.dto.LoginResponse;
import com.example.shorturlbackend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<LoginResponse> logout() {
        return ResponseEntity.ok(new LoginResponse(true, "退出成功", null));
    }

    @GetMapping("/check")
    public ResponseEntity<LoginResponse> check() {
        return ResponseEntity.ok(new LoginResponse(true, "已登录", null));
    }
}
