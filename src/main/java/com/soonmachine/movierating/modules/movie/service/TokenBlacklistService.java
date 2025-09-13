package com.soonmachine.movierating.modules.movie.service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class TokenBlacklistService {

    private final Map<String, Long> blacklistedJtiToExpiryMillis = new ConcurrentHashMap<>();

    public void blacklist(String jti, long expiryMillis) {
        blacklistedJtiToExpiryMillis.put(jti, expiryMillis);
    }

    public boolean isBlacklisted(String jti) {
        Long exp = blacklistedJtiToExpiryMillis.get(jti);
        if (exp == null) {
            return false;
        }
        long now = Instant.now().toEpochMilli();
        if (now >= exp) {
            blacklistedJtiToExpiryMillis.remove(jti);
            return false;
        }
        return true;
    }
}


