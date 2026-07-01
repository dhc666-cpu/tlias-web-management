package com.dhc.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;

@Component
public class JwtUtils {

    private static String secretKey;

    @Value("${jwt.secret-key}")
    public void setSecretKey(String key) {
        JwtUtils.secretKey = key;
    }

    /**
     * 生成 JWT 令牌
     * @param claimsMap 自定义数据
     * @return JWT 令牌字符串
     */
    public static String generateToken(Map<String, Object> claimsMap) {
        return Jwts.builder()
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .addClaims(claimsMap)
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 12))
                .compact();
    }

    /**
     * 解析 JWT 令牌
     * @param token JWT 令牌
     * @return Claims 对象，包含令牌中的数据
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody();
    }
}
