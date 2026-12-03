package com.crm.security;

public interface TokenStore {

    void save(String token, LoginUser user, long ttlSeconds);

    LoginUser get(String token);

    void remove(String token);
}
