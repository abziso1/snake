package com.example.snake.service;

import com.example.snake.dto.auth.LoginRequest;
import com.example.snake.dto.auth.RegisterRequest;
import com.example.snake.vo.LoginResponse;
import com.example.snake.vo.UserProfileVO;

public interface AuthService {

    UserProfileVO register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    UserProfileVO me(Long userId);
}
