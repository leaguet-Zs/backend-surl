// 文件：src/main/java/com/example/shorturlbackend/util/Base62Encoder.java
package com.example.shorturlbackend.service;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Component
public class Base62Encoder {
    private static final String BASE62_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int BASE = BASE62_CHARS.length();

    /**
     * 将十进制数字编码为BASE62字符串
     */
    public String encode(long number) {
        if (number == 0) {
            return "0";
        }

        StringBuilder sb = new StringBuilder();
        while (number > 0) {
            sb.insert(0, BASE62_CHARS.charAt((int)(number % BASE)));
            number /= BASE;
        }
        return sb.toString();
    }

    /**
     * 将BASE62字符串解码回十进制数字
     */
    public long decode(String base62Str) {
        long result = 0;
        for (int i = 0; i < base62Str.length(); i++) {
            char c = base62Str.charAt(i);
            int index = BASE62_CHARS.indexOf(c);
            if (index == -1) {
                throw new IllegalArgumentException("Invalid BASE62 character: " + c);
            }
            result = result * BASE + index;
        }
        return result;
    }

    /**
     * 从URL生成短码：计算URL的哈希值，然后进行BASE62编码
     */
    public String generateShortCodeFromUrl(String url) {
        try {
            // 使用SHA-256哈希算法，比MD5更安全
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(url.getBytes(StandardCharsets.UTF_8));

            // 取哈希值的前8个字节转换为long
            long hashValue = 0;
            for (int i = 0; i < 8; i++) {
                hashValue = (hashValue << 8) | (hashBytes[i] & 0xFF);
            }

            // 确保为正数
            hashValue = Math.abs(hashValue);

            // 进行BASE62编码
            String encoded = encode(hashValue);

            // 取前6位作为短码（可根据需要调整长度）
            if (encoded.length() > 6) {
                return encoded.substring(0, 6);
            }
            return encoded;

        } catch (NoSuchAlgorithmException e) {
            // 如果SHA-256不可用，使用简单的哈希作为后备方案
            return encode(Math.abs(url.hashCode()));
        }
    }
}