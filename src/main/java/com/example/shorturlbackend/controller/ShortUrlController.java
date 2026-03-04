package com.example.shorturlbackend.controller;

import com.example.shorturlbackend.dto.ShortUrlRequest;
import com.example.shorturlbackend.dto.ShortUrlResponse;
import com.example.shorturlbackend.service.ShortUrlService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/urls")
@RequiredArgsConstructor
public class ShortUrlController {
    private final ShortUrlService service;

    @PostMapping
    public ResponseEntity<ShortUrlResponse> create(@Valid @RequestBody ShortUrlRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @GetMapping
    public ResponseEntity<Page<ShortUrlResponse>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.list(keyword, page, size));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShortUrlResponse> update(@PathVariable Long id, @Valid @RequestBody ShortUrlRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Void> toggleStatus(@PathVariable Long id) {
        service.toggleStatus(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 获取指定短链的访问次数
     */
    @GetMapping("/{shortCode}/visit-count")
    public ResponseEntity<Long> getVisitCount(@PathVariable String shortCode) {
        Long visitCount = service.getVisitCount(shortCode);
        return ResponseEntity.ok(visitCount);
    }

    /**
     * 获取访问统计（按访问次数排序）
     */
    @GetMapping("/statistics")
    public ResponseEntity<Page<ShortUrlResponse>> getVisitStatistics(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.getVisitStatistics(page, size));
    }
}
