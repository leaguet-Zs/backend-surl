package com.example.shorturlbackend.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Data
public class ShortUrlRequest {
    @NotBlank(message = "名称不能为空")
    private String name;
    @NotBlank(message = "链接不能为空")
    @Pattern(regexp = "^https?://.+", message = "必须以 http 或 https 开头")
    private String originalUrl;
}
