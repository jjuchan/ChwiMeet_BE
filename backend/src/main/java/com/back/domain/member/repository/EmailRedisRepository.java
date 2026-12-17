package com.back.domain.member.repository;

import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class EmailRedisRepository {

    private static final String REDIS_KEY_PREFIX = "email:verify:signup:";
    private static final long TTL_SECONDS = 5 * 60L;

    // 인증 코드 확인에 성공한 이메일 표시 (이 시간 안에 회원가입을 마쳐야 함)
    private static final String VERIFIED_KEY_PREFIX = "email:verified:signup:";
    private static final long VERIFIED_TTL_SECONDS = 30 * 60L;

    private final StringRedisTemplate stringRedisTemplate;

    public void saveCode(String email, String code) {
        String key = buildKey(email);
        stringRedisTemplate.opsForValue()
                .set(key, code, TTL_SECONDS, TimeUnit.SECONDS);
    }

    @Nullable
    public String getCode(String email) {
        return stringRedisTemplate.opsForValue().get(buildKey(email));
    }

    public void deleteCode(String email) {
        stringRedisTemplate.delete(buildKey(email));
    }

    public void saveVerified(String email) {
        stringRedisTemplate.opsForValue()
                .set(VERIFIED_KEY_PREFIX + email, "1", VERIFIED_TTL_SECONDS, TimeUnit.SECONDS);
    }

    public boolean isVerified(String email) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(VERIFIED_KEY_PREFIX + email));
    }

    public void deleteVerified(String email) {
        stringRedisTemplate.delete(VERIFIED_KEY_PREFIX + email);
    }

    private String buildKey(String email) {
        return REDIS_KEY_PREFIX + email;
    }
}
