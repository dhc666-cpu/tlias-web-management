package com.dhc.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(redisConnectionFactory);

        // 设置键的序列化方式
        redisTemplate.setKeySerializer(StringRedisSerializer.UTF_8);
        // 设置哈希键的序列化方式
        redisTemplate.setHashKeySerializer(StringRedisSerializer.UTF_8);

        // 设置值的序列化方式 - 使用自定义的 RedisSerializer
        redisTemplate.setValueSerializer(createRedisSerializer());
        // 设置哈希值的序列化方式
        redisTemplate.setHashValueSerializer(createRedisSerializer());

        redisTemplate.afterPropertiesSet();
        return redisTemplate;
    }

    /**
     * 创建 Redis 序列化器
     * 使用 ObjectMapper 进行 JSON 序列化
     */
    private RedisSerializer<Object> createRedisSerializer() {
        return new RedisSerializer<Object>() {
            private final ObjectMapper objectMapper = new ObjectMapper()
                    .registerModule(new JavaTimeModule()) // 添加对Java 8日期时间类型的支持
                    .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // 禁用时间戳序列化

            @Override
            public byte[] serialize(Object object) {
                try {
                    return objectMapper.writeValueAsBytes(object);
                } catch (Exception e) {
                    throw new RuntimeException("Error serializing object", e);
                }
            }

            @Override
            public Object deserialize(byte[] bytes) {
                if (bytes == null || bytes.length == 0) {
                    return null;
                }
                try {
                    return objectMapper.readValue(bytes, Object.class);
                } catch (Exception e) {
                    throw new RuntimeException("Error deserializing object", e);
                }
            }
        };
    }
}
