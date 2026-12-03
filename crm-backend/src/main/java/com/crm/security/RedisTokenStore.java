package com.crm.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis 令牌存储：登录成功后写入 token 会话，支持有效期管理与分布式校验。
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "crm.redis.enabled", havingValue = "true")
public class RedisTokenStore implements TokenStore {

    private static final String PREFIX = "crm:token:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void save(String token, LoginUser user, long ttlSeconds) {
        try {
            redisTemplate.opsForValue().set(PREFIX + token, objectMapper.writeValueAsString(user), ttlSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new IllegalStateException("Redis 写入失败", e);
        }
    }

    @Override
    public LoginUser get(String token) {
        try {
            String json = redisTemplate.opsForValue().get(PREFIX + token);
            return json == null ? null : objectMapper.readValue(json, LoginUser.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void remove(String token) {
        redisTemplate.delete(PREFIX + token);
    }
}
