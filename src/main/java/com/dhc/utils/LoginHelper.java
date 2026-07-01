package com.dhc.utils;

import com.dhc.pojo.LoginInfo;
import com.dhc.service.RedisService;

import java.util.HashMap;
import java.util.Map;

public class LoginHelper {

    private static final long TOKEN_EXPIRE_SECONDS = 24 * 60 * 60;

    private LoginHelper() {
    }

    /**
     * Generate a JWT token, store it in Redis, and return a LoginInfo.
     *
     * @param id           user id
     * @param username     login username
     * @param displayName  display name
     * @param job          role/job identifier
     * @param redisService redis service for token storage
     */
    public static LoginInfo createLoginInfo(Integer id, String username, String displayName,
                                            Integer job, RedisService redisService) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", id);
        claims.put("username", username);
        claims.put("job", job);

        String token = JwtUtils.generateToken(claims);

        String redisKey = "token:" + id;
        redisService.set(redisKey, token, TOKEN_EXPIRE_SECONDS);

        return new LoginInfo(id, username, displayName, token);
    }
}
