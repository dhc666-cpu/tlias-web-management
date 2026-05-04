package com.dhc;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtTest {

    /*
    * 生成JWT令牌
    * */
    @Test
    public void testGenerateJwt(){
        Map<String,Object> dataMap = new HashMap<>();
        dataMap.put("id",1);
        dataMap.put("username","tom");

        String jwt = Jwts.builder()
                .signWith(SignatureAlgorithm.HS256, "ZGhjZGFzaHVhaWdl")//指定加密算法以及密钥
                .addClaims(dataMap) //添加自定义信息
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))//设置过期时间
                .compact();//生成令牌
        System.out.println(jwt);
    }

    /*
    * 解析JWT令牌
    * */
    @Test
    public void testParesJWT(){
        String token = "eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MSwidXNlcm5hbWUiOiJ0b20iLCJleHAiOjE3NzM2NDcyNTZ9.uAsofTYyBhNqHO5Kxc3p-L9MNcgUESwubw-CMaQW8hE";
        Claims claims = Jwts.parser()
                .setSigningKey("ZGhjZGFzaHVhaWdl")
                .parseClaimsJws(token)
                .getBody();
        System.out.println(claims);
    }
}
