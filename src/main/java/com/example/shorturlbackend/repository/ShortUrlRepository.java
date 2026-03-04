// 文件：src/main/java/com/example/shorturlbackend/repository/ShortUrlRepository.java
package com.example.shorturlbackend.repository;

import com.example.shorturlbackend.entity.ShortUrl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {
    ShortUrl findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    ShortUrl findByOriginalUrl(String originalUrl);  // 新增：根据原始URL查询

    Page<ShortUrl> findByNameContaining(String keyword, Pageable pageable);

    // 按访问次数降序排列
    Page<ShortUrl> findAllByOrderByVisitCountDesc(Pageable pageable);
}
