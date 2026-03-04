package com.example.shorturlbackend.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "short_urls", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"originalUrl"}) // 添加唯一约束
})
public class ShortUrl {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "original_url", nullable = false,unique = true, length = 2048)
    private String originalUrl;

    @Column(name = "short_code", nullable = false, unique = true, length = 20)
    private String shortCode;

    private Integer status = 1;

    @Column(name = "visit_count")
    private Long visitCount = 0L; // 访问次数，默认为0

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
