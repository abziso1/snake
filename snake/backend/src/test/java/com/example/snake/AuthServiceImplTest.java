package com.example.snake;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.example.snake.dto.auth.LoginRequest;
import com.example.snake.dto.auth.RegisterRequest;
import com.example.snake.entity.SysUser;
import com.example.snake.exception.BusinessException;
import com.example.snake.mapper.GameRecordMapper;
import com.example.snake.mapper.SysUserMapper;
import com.example.snake.security.JwtService;
import com.example.snake.service.impl.AuthServiceImpl;
import com.example.snake.vo.LoginResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private SysUserMapper sysUserMapper;

    @Mock
    private GameRecordMapper gameRecordMapper;

    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtService = new JwtService("unit-test-secret", 2);
        authService = new AuthServiceImpl(sysUserMapper, gameRecordMapper, passwordEncoder, jwtService);
    }

    @Test
    void shouldRejectDuplicateUsernameOnRegister() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("player1");
        request.setNickname("Player 1");
        request.setPassword("password123");

        SysUser existingUser = new SysUser();
        existingUser.setId(1L);
        when(sysUserMapper.selectOne(any())).thenReturn(existingUser);

        BusinessException exception = assertThrows(BusinessException.class, () -> authService.register(request));
        assertEquals("Username already exists", exception.getMessage());
    }

    @Test
    void shouldReturnJwtOnLogin() {
        LoginRequest request = new LoginRequest();
        request.setUsername("player1");
        request.setPassword("password123");

        SysUser user = new SysUser();
        user.setId(3L);
        user.setUsername("player1");
        user.setNickname("Player 1");
        user.setPasswordHash(passwordEncoder.encode("password123"));

        when(sysUserMapper.selectOne(any())).thenReturn(user);
        when(gameRecordMapper.selectBestScoreByUserId(3L)).thenReturn(120);

        LoginResponse response = authService.login(request);

        assertNotNull(response.getToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(120, response.getUser().getBestScore());
    }
}
