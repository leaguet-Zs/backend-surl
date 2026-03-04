package com.example.shorturlbackend.service;

import com.example.shorturlbackend.dto.LoginRequest;
import com.example.shorturlbackend.dto.LoginResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    
    @Value("${admin.username:admin}")
    private String adminUsername;
    
    @Value("${admin.password:admin123}")
    private String adminPassword;

    public LoginResponse login(LoginRequest request) {
        if (adminUsername.equals(request.getUsername()) && 
            adminPassword.equals(request.getPassword())) {
            return new LoginResponse(true, "登录成功", request.getUsername());
        }
        return new LoginResponse(false, "用户名或密码错误", null);
    }
}
