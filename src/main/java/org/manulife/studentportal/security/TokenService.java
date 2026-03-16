package org.manulife.studentportal.security;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class TokenService {

    private static final String ACTIVE_SESSION_PREFIX = "active_session:";

    private final RedisTemplate<String, String> redisTemplate;

    /**
     * Store the active session for a user (overwrites any previous session).
     */
    public void storeActiveSession(Long userId, String jti, long expirationMs) {
        String key = ACTIVE_SESSION_PREFIX + userId;
        redisTemplate.opsForValue().set(key, jti, expirationMs, TimeUnit.MILLISECONDS);
    }

    /**
     * Check if the given jti matches the active session for the user.
     */
    public boolean isActiveSession(Long userId, String jti) {
        String key = ACTIVE_SESSION_PREFIX + userId;
        String storedJti = redisTemplate.opsForValue().get(key);
        return jti.equals(storedJti);
    }

    /**
     * Remove the active session for a user (logout or admin termination).
     */
    public void removeActiveSession(Long userId) {
        String key = ACTIVE_SESSION_PREFIX + userId;
        redisTemplate.delete(key);
    }

    /**
     * Get the active session jti for a user (for admin views).
     */
    public String getActiveSessionJti(Long userId) {
        String key = ACTIVE_SESSION_PREFIX + userId;
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * Check if user has an active session.
     */
    public boolean hasActiveSession(Long userId) {
        String key = ACTIVE_SESSION_PREFIX + userId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * Batch lookup for admin list views to avoid one Redis call per user row.
     */
    public Set<Long> findUsersWithActiveSessions(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Set.of();
        }

        List<Long> orderedUserIds = userIds.stream().toList();
        List<String> keys = orderedUserIds.stream()
                .map(userId -> ACTIVE_SESSION_PREFIX + userId)
                .toList();

        List<String> sessionValues = redisTemplate.opsForValue().multiGet(keys);
        Set<Long> activeUserIds = new LinkedHashSet<>();

        if (sessionValues == null) {
            return activeUserIds;
        }

        for (int i = 0; i < orderedUserIds.size(); i++) {
            if (sessionValues.get(i) != null) {
                activeUserIds.add(orderedUserIds.get(i));
            }
        }

        return activeUserIds;
    }
}
