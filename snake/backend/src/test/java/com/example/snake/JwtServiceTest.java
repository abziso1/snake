package com.example.snake;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.snake.exception.BusinessException;
import com.example.snake.security.JwtService;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    @Test
    void shouldGenerateAndParseUserId() {
        JwtService jwtService = new JwtService("unit-test-secret", 1);
        String token = jwtService.generateToken(7L, "player7");

        Long userId = jwtService.parseUserId(token);

        assertEquals(7L, userId);
    }

    @Test
    void shouldRejectInvalidToken() {
        JwtService jwtService = new JwtService("unit-test-secret", 1);
        assertThrows(BusinessException.class, () -> jwtService.parseUserId("invalid-token"));
    }
}
