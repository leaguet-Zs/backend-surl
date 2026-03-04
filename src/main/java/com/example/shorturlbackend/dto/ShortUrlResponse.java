package com.example.shorturlbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShortUrlResponse {
    private Long id;
    private String name;
    private String originalUrl;
    private String shortCode;
    private Integer status;
    private LocalDateTime createdAt;
    private Long visitCount; // 访问次数
    private String fullShortUrl;
}
