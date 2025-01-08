package com.edupack.security.jwt;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.security.jwt
 * @DATE : 12/26/2024
 */
@Service
public class TokenBlacklistService {
    private final Map<String, Instant> blacklist = new ConcurrentHashMap<>();


    public void blacklistToken(String token, Instant expiration) {
        blacklist.put(token, expiration);
    }

    public boolean isBlacklisted(String token) {
        Instant expiration = blacklist.get(token);
        if(expiration != null){
            if(expiration.isAfter(Instant.now())){
                return true;
            }
            blacklist.remove(token); //Removes old blacklisted tokens
        }
        return false;
    }
}
