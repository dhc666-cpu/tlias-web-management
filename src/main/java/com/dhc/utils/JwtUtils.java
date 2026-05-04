package com.dhc.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.Map;

public class JwtUtils {

    private static final String SECRET_KEY = "ZGhjZGFzaHVhaWdl";

    /**
     * 生成 JWT 令牌
     * @param claimsMap 自定义数据
     * @return JWT 令牌字符串
     */
    public static String generateToken(Map<String, Object> claimsMap) {
        return Jwts.builder()
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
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
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }
}
