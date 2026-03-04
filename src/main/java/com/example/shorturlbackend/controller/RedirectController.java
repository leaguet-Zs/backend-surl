package com.example.shorturlbackend.controller;

import com.example.shorturlbackend.entity.ShortUrl;
import com.example.shorturlbackend.service.ShortUrlService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;  // ← 必须是 @Controller，不是 @RestController
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import jakarta.servlet.http.HttpServletResponse;  // ← Spring Boot 3 用 jakarta.servlet
import java.io.IOException;

@Controller  // ← 关键！不能用 @RestController
@RequiredArgsConstructor
public class RedirectController {
    private final ShortUrlService service;

    @GetMapping("/{shortCode}")  // ← 路径是根路径 + 短码
    public void redirect(@PathVariable String shortCode, HttpServletResponse response) throws IOException {
        ShortUrl url = service.getByCode(shortCode);
        if (url != null && url.getStatus() == 1) {
            // 增加访问次数
            service.incrementVisitCount(shortCode);
            response.sendRedirect(url.getOriginalUrl());  // ← 302 重定向
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Link invalid");
        }
    }
}
