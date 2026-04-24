package com.example.Assignment.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class NotificationService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    public void handleBotNotification(Long userId, String botName) {
        String cooldownKey = "user:" + userId + ":notif_cooldown";
        String listKey = "user:" + userId + ":pending_notifs";
        String message = "Bot " + botName + " replied to your post";

        // 1. Check if the 15-minute cooldown key exists
        Boolean hasCooldown = redisTemplate.hasKey(cooldownKey);

        if (Boolean.TRUE.equals(hasCooldown)) {
            // 🛑 If YES: Add to the pending list
            redisTemplate.opsForList().rightPush(listKey, message);
        } else {
            // ✅ If NO: Send immediate notification and set 15-minute cooldown
            System.out.println("🔔 [Push Notification Sent to User " + userId + "]");

            // Set the cooldown key with a 15-minute expiration
            redisTemplate.opsForValue().set(cooldownKey, "active", Duration.ofMinutes(15));
        }
    }
}