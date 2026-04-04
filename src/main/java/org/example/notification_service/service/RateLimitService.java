package org.example.notification_service.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.notification_service.domain.model.NotificationChannel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class RateLimitService {
    private final StringRedisTemplate stringRedisTemplate;
    @Value("${notification.rate-limit.email}")
    private int emailLimit;
    @Value("${notification.rate-limit.sms}")
    private int smsLimit;
    @Value("${notification.rate-limit.push}")
    private int pushLimit;
    @Value("${notification.rate-limit.webhook}")
    private int webhookLimit;

    private Map<NotificationChannel, Integer> limits;

    @PostConstruct
    public void init(){
        limits = Map.of(
                NotificationChannel.EMAIL, emailLimit,
                NotificationChannel.SMS, smsLimit,
                NotificationChannel.PUSH, pushLimit,
                NotificationChannel.WEBHOOK, webhookLimit
        );
        log.info("Rate Limits инициализированы: {}", limits);

    }
    public boolean isAllowed(NotificationChannel channel){
        String key = "rate_limit:" + channel.name();
        long now = Instant.now().toEpochMilli();
        int limit = limits.get(channel);

        stringRedisTemplate.opsForZSet().removeRangeByScore(key, 0, now - 60_000);
        Long count = stringRedisTemplate.opsForZSet().zCard(key);
        long current = count != null? count:0;
        if(current >= limit){
            log.warn("Rate limit исчерпан: channel = {}, count = {}/{}", channel, current, limit);
            return false;
        }
        String value = now + ":" + UUID.randomUUID();
        stringRedisTemplate.opsForZSet().add(key, value, now);
        stringRedisTemplate.expire(key, 61, TimeUnit.SECONDS);
        return true;
    }

}
