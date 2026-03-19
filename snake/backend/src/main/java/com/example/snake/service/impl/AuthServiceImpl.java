package com.example.snake.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.snake.dto.auth.LoginRequest;
import com.example.snake.dto.auth.RegisterRequest;
import com.example.snake.entity.SysUser;
import com.example.snake.exception.BusinessException;
import com.example.snake.mapper.GameRecordMapper;
import com.example.snake.mapper.SysUserMapper;
import com.example.snake.security.JwtService;
import com.example.snake.service.AuthService;
import com.example.snake.vo.LoginResponse;
import com.example.snake.vo.UserProfileVO;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final GameRecordMapper gameRecordMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public UserProfileVO register(RegisterRequest request) {
        SysUser existingUser = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername()));
        if (existingUser != null) {
            throw new BusinessException("Username already exists");
        }

        LocalDateTime now = LocalDateTime.now();
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setNickname(request.getNickname());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        sysUserMapper.insert(user);
        return mapUser(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername()));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(401, "Username or password is incorrect");
        }

        String token = jwtService.generateToken(user.getId(), user.getUsername());
        return new LoginResponse(token, "Bearer", mapUser(user));
    }

    @Override
    public UserProfileVO me(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "User not found");
        }
        return mapUser(user);
    }

    private UserProfileVO mapUser(SysUser user) {
        Integer bestScore = gameRecordMapper.selectBestScoreByUserId(user.getId());
        return new UserProfileVO(user.getId(), user.getUsername(), user.getNickname(), bestScore == null ? 0 : bestScore);
    }
}
