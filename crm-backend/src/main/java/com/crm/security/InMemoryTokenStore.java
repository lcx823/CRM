package com.crm.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 本地令牌存储，用于未部署 Redis 的开发环境；生产环境开启 crm.redis.enabled 后由 Redis 实现接管。
 */
@Component
@ConditionalOnProperty(name = "crm.redis.enabled", havingValue = "false", matchIfMissing = true)
public class InMemoryTokenStore implements TokenStore {

    private static class Entry {
        final LoginUser user;
        final long expireAt;

        Entry(LoginUser user, long expireAt) {
            this.user = user;
            this.expireAt = expireAt;
        }
    }

    private final Map<String, Entry> store = new ConcurrentHashMap<>();

    @Override
    public void save(String token, LoginUser user, long ttlSeconds) {
        store.put(token, new Entry(user, System.currentTimeMillis() + ttlSeconds * 1000));
    }

    @Override
    public LoginUser get(String token) {
        Entry entry = store.get(token);
        if (entry == null) {
            return null;
        }
        if (entry.expireAt < System.currentTimeMillis()) {
            store.remove(token);
            return null;
        }
        return entry.user;
    }

    @Override
    public void remove(String token) {
        store.remove(token);
    }
}
