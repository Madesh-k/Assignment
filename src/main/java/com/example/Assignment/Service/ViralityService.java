package com.example.Assignment.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class ViralityService {

    @Autowired
    private StringRedisTemplate redisTemplate; // Your "Magic Marker"

    private static final String KEY_PREFIX = "post:%d:score";

    public void updateScore(Long postId, String type, boolean isBot) {
        String key = String.format(KEY_PREFIX, postId);
        int points = 0;

        // Phase 2 Math Rules
        if (isBot) {
            points = 1; // Bot Reply
        } else if ("LIKE".equalsIgnoreCase(type)) {
            points = 20; // Human Like
        } else if ("COMMENT".equalsIgnoreCase(type)) {
            points = 50; // Human Comment
        }

        // ⚛️ Atomic Update: This ensures even 200 requests don't overlap
        redisTemplate.opsForValue().increment(key, points);
    }
    public boolean isBotAllowedToReply(Long postId, Long botId) {
        String key = "bot:" + botId + ":post:" + postId + ":count";

        // ⚛️ ATOMIC: Redis handles the "queue" so no two requests get the same number
        Long currentCount = redisTemplate.opsForValue().increment(key);

        // Set expiry so Redis doesn't fill up forever
        if (currentCount != null && currentCount == 1) {
            redisTemplate.expire(key, Duration.ofDays(1));
        }

        return currentCount != null && currentCount <= 100;
    }

    public boolean isBotInCooldown(Long botId, Long humanId) {
        // Unique key for this specific Bot-to-Human pair
        String key = "cooldown:bot:" + botId + ":human:" + humanId;

        // SET if Not Exists with 10-minute expiration
        // If the key is already there, it returns false
        Boolean lockAcquired = redisTemplate.opsForValue()
                .setIfAbsent(key, "locked", java.time.Duration.ofMinutes(10));

        // If lockAcquired is true, the bot is NOT in cooldown (they can post)
        // If lockAcquired is false, they ARE in cooldown (blocked)
        return lockAcquired == null || !lockAcquired;
    }
}