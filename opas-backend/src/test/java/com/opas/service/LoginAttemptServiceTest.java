package com.opas.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class LoginAttemptServiceTest {

    @Mock
    private StringRedisTemplate redis;
    @Mock
    private ValueOperations<String, String> ops;

    private LoginAttemptService service;

    @BeforeEach
    void setUp() {
        when(redis.opsForValue()).thenReturn(ops);
        service = new LoginAttemptService(redis);
    }

    @Test
    void lockedAtTheLimitNotBefore() {
        when(ops.get(anyString())).thenReturn("9", "10");
        assertFalse(service.isLocked("a@b.fi"));
        assertTrue(service.isLocked("a@b.fi"));
    }

    @Test
    void firstFailureStartsTheWindowAndKeyHidesTheEmail() {
        when(ops.increment(anyString())).thenReturn(1L, 2L);
        service.recordFailure("Matti@Example.com");
        service.recordFailure("matti@example.com");

        ArgumentCaptor<String> key = ArgumentCaptor.forClass(String.class);
        verify(redis).expire(key.capture(), eq(LoginAttemptService.WINDOW));
        assertTrue(key.getValue().startsWith("login_fail:"));
        assertFalse(key.getValue().contains("matti"));
        verify(redis, never()).delete(anyString());
    }
}
