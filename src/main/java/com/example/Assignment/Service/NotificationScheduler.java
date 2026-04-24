package com.example.Assignment.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class NotificationScheduler {

    @Autowired
    private StringRedisTemplate redisTemplate;

    // Runs every 5 minutes (300,000 ms)
    @Scheduled(fixedRate = 300000)
    public void runCronSweeper() {
        // Find all keys that have pending notifications
        Set<String> keys = redisTemplate.keys("user:*:pending_notifs");

        if (keys == null || keys.isEmpty()) return;

        for (String key : keys) {
            // 1. Get all messages from the list
            List<String> messages = redisTemplate.opsForList().range(key, 0, -1);

            if (messages != null && !messages.isEmpty()) {
                String firstBotMsg = messages.get(0); // e.g., "Bot Alpha replied..."
                int othersCount = messages.size() - 1;

                // 2. Log the summarized message
                System.out.println("📦 [Summarized Push Notification]: " + firstBotMsg +
                        " and [" + othersCount + "] others interacted with your posts.");

                // 3. Clear the Redis list
                redisTemplate.delete(key);
            }
        }
    }
}
