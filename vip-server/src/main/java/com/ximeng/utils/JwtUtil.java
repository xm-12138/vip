package com.ximeng.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

public class JwtUtil {

    /**
     * 生成 JWT（使用 JJWT 0.12.6 新 API）
     * @param secretKey 秘钥（必须 ≥32 字符，建议 64 字符增强安全性）
     * @param ttlMillis 过期时间（毫秒）
     * @param claims 自定义载荷信息
     * @return JWT 字符串
     */
    public static String createJWT(String secretKey, long ttlMillis, Map<String, Object> claims) {
        // 1. 生成符合 HS256 算法的秘钥（新 API 强制要求）
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));

        // 2. 计算过期时间
        long expirationTime = System.currentTimeMillis() + ttlMillis;

        // 3. 构建 JWT（新 API 链式调用）
        return Jwts.builder()
                .claims(claims) // 替代旧的 setClaims()
                .expiration(new Date(expirationTime)) // 替代旧的 setExpiration()
                .signWith(key) // 自动识别算法（无需手动指定 SignatureAlgorithm）
                .compact();
    }

    /**
     * 解析 JWT（使用 JJWT 0.12.6 新 API）
     * @param secretKey 生成时使用的秘钥
     * @param token 待解析的 JWT 字符串
     * @return 解析后的载荷信息
     */
    public static Claims parseJWT(String secretKey, String token) {
        // 1. 生成与签名时一致的秘钥
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));

        // 2. 解析 Token（使用新的 parserBuilder() API）
        return Jwts.parser() // 注意：JJWT 0.12.6 中 parser() 是新方法，替代了旧的 parserBuilder()
                .verifyWith(key) // 替代旧的 setSigningKey()
                .build() // 构建解析器
                .parseSignedClaims(token) // 替代旧的 parseClaimsJws()
                .getPayload(); // 获取载荷
    }
}