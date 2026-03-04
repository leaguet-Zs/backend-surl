// 文件：src/main/java/com/example/shorturlbackend/service/ShortUrlService.java
package com.example.shorturlbackend.service;

import com.example.shorturlbackend.dto.ShortUrlRequest;
import com.example.shorturlbackend.dto.ShortUrlResponse;
import com.example.shorturlbackend.entity.ShortUrl;
import com.example.shorturlbackend.repository.ShortUrlRepository;
import com.example.shorturlbackend.service.Base62Encoder;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class ShortUrlService {
    private final ShortUrlRepository repository;
    private final Base62Encoder base62Encoder;
    private final String BASE_URL = "http://localhost:8080/";

    // 用于处理哈希冲突的计数器
    private final AtomicInteger collisionCounter = new AtomicInteger(0);

    @Transactional
    public ShortUrlResponse create(ShortUrlRequest request) {
        // 1. 先检查原始URL是否已存在
        ShortUrl existingUrl = repository.findByOriginalUrl(request.getOriginalUrl());
        if (existingUrl != null) {
            // 如果已存在，直接返回已有的短链
            return convertToResponse(existingUrl);
        }

        // 2. 创建新的短链记录
        ShortUrl newUrl = new ShortUrl();
        newUrl.setName(request.getName());
        newUrl.setOriginalUrl(request.getOriginalUrl());

        // 3. 生成短码（使用BASE62编码）
        String shortCode = generateUniqueShortCode(request.getOriginalUrl());
        newUrl.setShortCode(shortCode);

        try {
            // 4. 保存到数据库
            repository.save(newUrl);
        } catch (DataIntegrityViolationException e) {
            // 处理并发情况：多个请求同时创建同一个URL
            // 重新查询，可能另一个线程已经创建了
            ShortUrl duplicateUrl = repository.findByOriginalUrl(request.getOriginalUrl());
            if (duplicateUrl != null) {
                return convertToResponse(duplicateUrl);
            }
            // 如果是短码冲突，重新生成
            throw new RuntimeException("短码生成失败，请重试: " + e.getMessage());
        }

        return convertToResponse(newUrl);
    }

    /**
     * 生成唯一的短码
     */
    private String generateUniqueShortCode(String originalUrl) {
        String shortCode;
        int attempts = 0;
        final int MAX_ATTEMPTS = 5;  // 最大尝试次数，防止无限循环

        do {
            // 基于URL生成短码
            String baseCode = base62Encoder.generateShortCodeFromUrl(originalUrl);

            // 如果是重试（处理哈希冲突），添加序号
            if (attempts > 0) {
                int counterValue = collisionCounter.incrementAndGet();
                // 在URL后面添加序号，生成不同的哈希值
                String saltedUrl = originalUrl + "#" + counterValue;
                baseCode = base62Encoder.generateShortCodeFromUrl(saltedUrl);
            }

            shortCode = baseCode;
            attempts++;

            // 检查短码是否已存在
            if (!repository.existsByShortCode(shortCode)) {
                return shortCode;
            }

        } while (attempts < MAX_ATTEMPTS);

        // 如果多次尝试后仍然冲突，使用UUID作为后备方案
        String uuidCode = java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        while (repository.existsByShortCode(uuidCode)) {
            uuidCode = java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        }

        return uuidCode;
    }

    public Page<ShortUrlResponse> list(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ShortUrl> result = StringUtils.hasText(keyword)
                ? repository.findByNameContaining(keyword, pageable)
                : repository.findAll(pageable);
        return result.map(this::convertToResponse);
    }

    @Transactional
    public void toggleStatus(Long id) {
        ShortUrl url = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("短链不存在"));
        url.setStatus(url.getStatus() == 1 ? 0 : 1);
        repository.save(url);
    }

    @Transactional
    public ShortUrlResponse update(Long id, ShortUrlRequest request) {
        ShortUrl url = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("短链不存在"));
        url.setName(request.getName());
        url.setOriginalUrl(request.getOriginalUrl());
        repository.save(url);
        return convertToResponse(url);
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }

    public ShortUrl getByCode(String code) {
        return repository.findByShortCode(code);
    }

    /**
     * 增加访问次数
     */
    @Transactional
    public void incrementVisitCount(String shortCode) {
        ShortUrl url = repository.findByShortCode(shortCode);
        if (url != null) {
            url.setVisitCount(url.getVisitCount() + 1);
            repository.save(url);
        }
    }

    /**
     * 获取指定短链的访问次数
     */
    public Long getVisitCount(String shortCode) {
        ShortUrl url = repository.findByShortCode(shortCode);
        return url != null ? url.getVisitCount() : 0L;
    }

    /**
     * 获取所有短链的访问统计（按访问次数排序）
     */
    public Page<ShortUrlResponse> getVisitStatistics(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "visitCount"));
        Page<ShortUrl> result = repository.findAll(pageable);
        return result.map(this::convertToResponse);
    }

    private ShortUrlResponse convertToResponse(ShortUrl url) {
        return new ShortUrlResponse(
                url.getId(),
                url.getName(),
                url.getOriginalUrl(),
                url.getShortCode(),
                url.getStatus(),
                url.getCreatedAt(),
                url.getVisitCount(), // 添加访问次数
                BASE_URL + url.getShortCode()
        );
    }

    /**
     * 新增：根据原始URL获取短链（如果存在）
     */
    public ShortUrlResponse getByOriginalUrl(String originalUrl) {
        ShortUrl url = repository.findByOriginalUrl(originalUrl);
        if (url == null) {
            throw new RuntimeException("短链不存在");
        }
        return convertToResponse(url);
    }
}
